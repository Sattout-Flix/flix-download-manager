package ir.amirab.downloader.downloaditem.media

import ir.amirab.util.platform.Platform
import ir.amirab.util.platform.isWindows
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/**
 * A third party executable we need.
 * On windows, it's downloaded from its official GitHub releases on first use and checked against
 * the published SHA-256. On other systems the one that is installed in the PATH is used.
 */
data class MediaTool(
    val name: String,
    val downloadUrl: String,
    val checksumUrl: String,
    /** executables to pick from the archive, empty if the download is the executable itself */
    val zipEntries: List<String> = emptyList(),
    /** how often to look for a new version, null means never */
    val updateInterval: Long? = null,
) {
    val assetName get() = downloadUrl.substringAfterLast('/')
    val executables get() = zipEntries.ifEmpty { listOf(assetName) }

    companion object {
        private const val DAY = 24 * 60 * 60 * 1000L

        // sites change all the time, an outdated yt-dlp stops working soon
        val YtDlp = MediaTool(
            name = "yt-dlp",
            downloadUrl = "https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp.exe",
            checksumUrl = "https://github.com/yt-dlp/yt-dlp/releases/latest/download/SHA2-256SUMS",
            updateInterval = 2 * DAY,
        )

        // yt-dlp needs a javascript runtime for YouTube
        val Deno = MediaTool(
            name = "deno",
            downloadUrl = "https://github.com/denoland/deno/releases/latest/download/deno-x86_64-pc-windows-msvc.zip",
            checksumUrl = "https://github.com/denoland/deno/releases/latest/download/deno-x86_64-pc-windows-msvc.zip.sha256sum",
            zipEntries = listOf("deno.exe"),
            updateInterval = 60 * DAY,
        )
        val Ffmpeg = MediaTool(
            name = "ffmpeg",
            downloadUrl = "https://github.com/yt-dlp/FFmpeg-Builds/releases/download/latest/ffmpeg-master-latest-win64-gpl.zip",
            checksumUrl = "https://github.com/yt-dlp/FFmpeg-Builds/releases/download/latest/checksums.sha256",
            zipEntries = listOf("ffmpeg.exe", "ffprobe.exe"),
        )
    }
}

class MediaTools(
    private val directory: File,
    client: Lazy<OkHttpClient>,
    private val managed: Boolean = Platform.isWindows(),
) {
    private val client by client
    private val lock = Mutex()

    /** @return the executable, or null if it's not managed by us and isn't installed */
    suspend fun get(tool: MediaTool, onProgress: (Int?) -> Unit = {}): File? {
        if (!managed) return findInPath(tool.name)
        return lock.withLock {
            withContext(Dispatchers.IO) { ensureInstalled(tool, onProgress) }
        }
    }

    private fun findInPath(name: String): File? {
        return System.getenv("PATH").orEmpty()
            .split(File.pathSeparator)
            .map { File(it, name) }
            .firstOrNull { it.isFile && it.canExecute() }
    }

    private suspend fun ensureInstalled(tool: MediaTool, onProgress: (Int?) -> Unit): File {
        val toolDir = directory.resolve(tool.name)
        val executable = toolDir.resolve(tool.executables.first())
        val installed = tool.executables.all { toolDir.resolve(it).isFile }
        val checksumFile = toolDir.resolve("checksum.txt")
        if (installed) {
            val interval = tool.updateInterval ?: return executable
            if (System.currentTimeMillis() - checksumFile.lastModified() < interval) return executable
        }
        try {
            onProgress(null)
            val expected = fetchChecksum(tool)
            if (installed && checksumFile.isFile && checksumFile.readText() == expected) {
                checksumFile.setLastModified(System.currentTimeMillis())
                return executable
            }
            install(tool, toolDir, expected, onProgress)
            checksumFile.writeText(expected)
        } catch (e: IOException) {
            // no internet, or the old executable is in use. what we already have probably still works
            if (!installed) {
                throw MediaExtractorException("Can't download ${tool.name}: ${e.localizedMessage}", e)
            }
        }
        return executable
    }

    private fun fetchChecksum(tool: MediaTool): String {
        val text = client.newCall(Request.Builder().url(tool.checksumUrl).build()).execute().use {
            if (!it.isSuccessful) throw IOException("HTTP ${it.code} for ${tool.checksumUrl}")
            it.body.string()
        }
        return parseChecksum(text, tool.assetName)
            ?: throw IOException("no checksum is published for ${tool.assetName}")
    }

    private suspend fun install(tool: MediaTool, toolDir: File, expected: String, onProgress: (Int?) -> Unit) {
        toolDir.mkdirs()
        val temp = toolDir.resolve("${tool.assetName}.download")
        try {
            val actual = download(tool.downloadUrl, temp, onProgress)
            if (!actual.equals(expected, ignoreCase = true)) {
                throw IOException("checksum of ${tool.assetName} doesn't match")
            }
            if (tool.zipEntries.isEmpty()) {
                replace(temp, toolDir.resolve(tool.assetName))
            } else {
                extract(temp, tool.zipEntries, toolDir)
            }
        } finally {
            temp.delete()
        }
    }

    private suspend fun download(url: String, to: File, onProgress: (Int?) -> Unit): String {
        val digest = MessageDigest.getInstance("SHA-256")
        client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code} for $url")
            val length = response.body.contentLength()
            var written = 0L
            var lastPercent = -1
            response.body.byteStream().use { input ->
                to.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        digest.update(buffer, 0, count)
                        written += count
                        if (length > 0) {
                            val percent = (written * 100 / length).toInt()
                            if (percent != lastPercent) {
                                lastPercent = percent
                                onProgress(percent)
                            }
                        }
                    }
                }
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun extract(zip: File, entries: List<String>, to: File) {
        val remaining = entries.toMutableSet()
        ZipInputStream(zip.inputStream().buffered()).use { input ->
            while (remaining.isNotEmpty()) {
                val entry = input.nextEntry ?: break
                // only the known names are written, entry paths are never used as a path
                val name = entry.name.substringAfterLast('/')
                if (entry.isDirectory || !remaining.remove(name)) continue
                val temp = to.resolve("$name.download")
                temp.outputStream().use { input.copyTo(it) }
                replace(temp, to.resolve(name))
            }
        }
        if (remaining.isNotEmpty()) throw IOException("${zip.name} doesn't contain $remaining")
    }

    private fun replace(from: File, to: File) {
        Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING)
        to.setExecutable(true)
    }

    companion object {
        private val hashRegex = "\\b[0-9a-fA-F]{64}\\b".toRegex()

        /** supports "sha256sum" lists and the output of powershell's Get-FileHash which has only one file */
        fun parseChecksum(text: String, fileName: String): String? {
            for (line in text.lines()) {
                val columns = line.trim().split("\\s+".toRegex(), limit = 2)
                if (columns.size == 2 && columns[1].removePrefix("*") == fileName && hashRegex.matches(columns[0])) {
                    return columns[0].lowercase()
                }
            }
            return hashRegex.findAll(text).map { it.value.lowercase() }.toList().singleOrNull()
        }
    }
}
