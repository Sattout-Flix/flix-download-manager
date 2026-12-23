package ir.amirab.downloader.downloaditem.media

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

class YtDlpMediaExtractor(
    private val tools: MediaTools,
) : MediaExtractor {

    override suspend fun probe(source: MediaSource, quality: MediaQuality): MediaInfo {
        val command = baseCommand(source) { } + formatArguments(quality) + listOf("--dump-json", "--", source.link)
        var json: String? = null
        run(command, headersConfig(source.headers)) { line -> if (line.startsWith("{")) json = line }
        val info = json?.let { Json.parseToJsonElement(it).jsonObject }
            ?: throw MediaExtractorException("yt-dlp returned no information about this link")
        return MediaInfo(
            title = info["title"].stringOrNull() ?: "video",
            duration = info["duration"].doubleOrNull(),
            size = (info["filesize"].doubleOrNull()
                ?: info["filesize_approx"].doubleOrNull()
                ?: estimateSize(info["tbr"].doubleOrNull(), info["duration"].doubleOrNull()))?.toLong(),
        )
    }

    override suspend fun download(
        request: MediaDownloadRequest,
        onProgress: (MediaProgress) -> Unit,
    ): File {
        val onToolProgress: (Int?) -> Unit = { onProgress(MediaProgress.PreparingTools(it)) }
        val base = baseCommand(request.source, onToolProgress)
        val ffmpeg = tools.get(MediaTool.Ffmpeg, onToolProgress)
            ?: throw MediaExtractorException("ffmpeg is not installed")
        val directory = request.workingDirectory.apply { mkdirs() }
        val command = base + formatArguments(request.quality) + buildList {
            add("--ffmpeg-location"); add(ffmpeg.parentFile.path)
            add("--paths"); add(directory.path)
            // the title isn't used here, so there is no invalid character or path length problem
            add("--output"); add("$OUTPUT_NAME.%(ext)s")
            add("--continue"); add("--no-mtime")
            if (request.speedLimit > 0) {
                // the limit is for each connection, so there must be only one
                add("--limit-rate"); add(request.speedLimit.toString())
            } else {
                add("--concurrent-fragments"); add(request.connectionCount.coerceIn(1, 16).toString())
                // otherwise the files of YouTube have only one connection
                add("--extractor-args"); add("youtube:formats=dashy")
            }
            add("--print"); add("before_dl:$PREFIX|total|%(filesize,filesize_approx)s|%(format_id)s|%(tbr)s|%(duration)s")
            add("--print"); add("after_move:$PREFIX|file|%(filepath)s")
            // "--print" makes it quiet
            add("--progress"); add("--newline")
            add("--progress-template")
            add("download:$PREFIX|progress|%(info.format_id)s|%(progress.downloaded_bytes)s|%(progress.total_bytes,progress.total_bytes_estimate)s")
            add("--progress-template"); add("postprocess:$PREFIX|processing")
            add("--"); add(request.source.link)
        }
        val progress = ProgressTracker(directory)
        var file: File? = null
        run(command, headersConfig(request.source.headers)) { line ->
            val columns = line.split('|')
            if (columns.first() != PREFIX) return@run
            when (columns.getOrNull(1)) {
                "total" -> {
                    progress.total = (columns[2].toDoubleOrNull()
                        ?: estimateSize(columns.getOrNull(4)?.toDoubleOrNull(), columns.getOrNull(5)?.toDoubleOrNull()))
                        ?.toLong()
                    progress.isSingleFile = '+' !in columns[3]
                }

                "progress" -> onProgress(
                    progress.update(
                        formatId = columns[2],
                        downloaded = columns[3].toDoubleOrNull()?.toLong(),
                        total = columns[4].toDoubleOrNull()?.toLong(),
                    )
                )

                "processing" -> onProgress(MediaProgress.Processing)
                "file" -> file = File(line.substringAfter("$PREFIX|file|"))
            }
        }
        return file?.takeIf { it.isFile }
            ?: throw MediaExtractorException("yt-dlp finished without a file")
    }

    private suspend fun baseCommand(source: MediaSource, onToolProgress: (Int?) -> Unit): List<String> {
        val ytDlp = tools.get(MediaTool.YtDlp, onToolProgress)
            ?: throw MediaExtractorException("yt-dlp is not installed")
        // only the pages of some sites need it
        val deno = if (source.isStream) null else tools.get(MediaTool.Deno, onToolProgress)
        return buildList {
            add(ytDlp.path)
            // the user's own yt-dlp config must not change what we do
            add("--ignore-config")
            // the headers can have cookies, and every program can see the arguments of the others. so they are sent to stdin
            add("--config-locations"); add("-")
            if (source.isStream) {
                // don't let the extractor of a site look for its page
                add("--use-extractors"); add("generic")
            }
            add("--no-playlist")
            add("--no-colors")
            add("--encoding"); add("utf-8")
            add("--socket-timeout"); add("30")
            if (deno != null) {
                add("--js-runtimes"); add("deno:${deno.path}")
            }
        }
    }

    /**
     * runs the command and suspends until it's finished.
     * the process (and its children, like ffmpeg) are killed on cancellation
     */
    private suspend fun run(
        command: List<String>,
        config: String,
        onLine: (String) -> Unit,
    ): Unit = withContext(Dispatchers.IO) {
        val process = ProcessBuilder(command)
            .apply { environment()["PYTHONIOENCODING"] = "utf-8" }
            .start()
        // it fails if the process is already closed, the exit code tells why
        runCatching { process.outputStream.use { it.write(config.toByteArray()) } }
        // blocking reads don't notice the cancellation, killing the process ends them
        val killer = launch {
            try {
                awaitCancellation()
            } finally {
                process.killTree()
            }
        }
        val errors = ArrayDeque<String>()
        val errorReader = thread(isDaemon = true, name = "yt-dlp-stderr") {
            runCatching {
                process.errorStream.bufferedReader().forEachLine {
                    // yt-dlp reports the progress of the post processors here
                    if (it.startsWith("$PREFIX|")) {
                        onLine(it)
                        return@forEachLine
                    }
                    synchronized(errors) {
                        errors.addLast(it)
                        if (errors.size > 50) errors.removeFirst()
                    }
                }
            }
        }
        try {
            process.inputStream.bufferedReader().forEachLine(onLine)
            val exitCode = process.waitFor()
            ensureActive()
            errorReader.join(2_000)
            if (exitCode != 0) {
                val message = synchronized(errors) {
                    errors.lastOrNull { it.startsWith("ERROR:") } ?: errors.lastOrNull()
                }
                throw MediaExtractorException(message?.removePrefix("ERROR:")?.trim() ?: "yt-dlp exit code $exitCode")
            }
        } catch (e: IOException) {
            ensureActive() // the pipe is broken because we killed the process
            throw e
        } finally {
            killer.cancel()
        }
    }

    private fun Process.killTree() {
        // yt-dlp.exe is a launcher that runs itself again, so killing only the parent isn't enough
        val children = runCatching { descendants().toList() }.getOrDefault(emptyList())
        children.forEach { it.destroyForcibly() }
        destroyForcibly()
        runCatching {
            waitFor(5, TimeUnit.SECONDS)
            children.forEach { it.onExit().get(5, TimeUnit.SECONDS) }
        }
    }

    /** video and audio are separate files with their own progress, this reports the sum of them */
    private class ProgressTracker(private val directory: File) {
        var total: Long? = null
        var isSingleFile = false
        private val downloaded = mutableMapOf<String, Long>()
        private val totals = mutableMapOf<String, Long>()
        private val finishedBefore: Map<String, Long> = directory.listFiles().orEmpty()
            .mapNotNull { file ->
                finishedFormatRegex.matchEntire(file.name)?.let { it.groupValues[1] to file.length() }
            }.toMap()

        fun update(formatId: String, downloaded: Long?, total: Long?): MediaProgress.Downloading {
            downloaded?.let { this.downloaded[formatId] = it }
            total?.let { totals[formatId] = it }
            val sum = (finishedBefore + this.downloaded).values.sum()
            val knownTotal = (finishedBefore + totals).values.sum()
            return MediaProgress.Downloading(
                downloaded = sum,
                // estimated sizes can be smaller than the real one
                total = (this.total ?: knownTotal.takeIf { isSingleFile && it > 0 })?.let { maxOf(it, knownTotal, sum) },
            )
        }

        companion object {
            private val finishedFormatRegex = "$OUTPUT_NAME\\.f([^.]+)\\.(?!.*(part|ytdl))[^.]+".toRegex()
        }
    }

    companion object {
        private const val PREFIX = "FLIX"
        private const val OUTPUT_NAME = "media"

        /** streams don't have a size, only the kilobits per second */
        private fun estimateSize(bitrate: Double?, duration: Double?): Double? {
            return if (bitrate == null || duration == null) null else bitrate * 1000 / 8 * duration
        }

        // these belong to one request of the browser, yt-dlp has its own
        private val ignoredHeaders = setOf(
            "host", "connection", "content-length", "transfer-encoding", "te", "upgrade-insecure-requests",
            "accept", "accept-encoding", "range", "cache-control", "pragma", "priority",
        )
        private val ignoredHeaderPrefixes = listOf("if-", "sec-", "proxy-")
        private val headerNameRegex = "[A-Za-z0-9_-]+".toRegex()

        /** the content of a yt-dlp config file */
        fun headersConfig(headers: Map<String, String>?): String {
            return headers.orEmpty().filter { (name, value) ->
                val lowercaseName = name.lowercase()
                headerNameRegex.matches(name)
                        && lowercaseName !in ignoredHeaders
                        && ignoredHeaderPrefixes.none { lowercaseName.startsWith(it) }
                        // a line break would be a new option
                        && value.isNotEmpty() && value.all { it in ' '..'~' }
            }.map { (name, value) ->
                // it's parsed like a shell command
                "--add-headers '${"$name:$value".replace("'", "'\"'\"'")}'\n"
            }.joinToString("")
        }

        fun formatArguments(quality: MediaQuality): List<String> {
            return if (quality.isAudio) {
                listOf(
                    "--format", "bestaudio/best",
                    "--format-sort", if (quality == MediaQuality.AudioM4a) "acodec:aac" else "abr",
                    "--extract-audio", "--audio-format", quality.extension, "--audio-quality", "0",
                )
            } else {
                // h264/aac plays everywhere, but the resolution is more important:
                // above 1080p YouTube has only vp9/av1
                val resolution = quality.maxHeight?.let { "res:$it" } ?: "res"
                listOf(
                    "--format", "bestvideo*+bestaudio/best",
                    "--format-sort", "$resolution,vcodec:h264,acodec:aac",
                    "--merge-output-format", quality.extension,
                    "--remux-video", quality.extension,
                )
            }
        }

        private fun JsonElement?.stringOrNull() = (this as? JsonPrimitive)?.contentOrNull
        private fun JsonElement?.doubleOrNull() = (this as? JsonPrimitive)?.doubleOrNull
    }
}
