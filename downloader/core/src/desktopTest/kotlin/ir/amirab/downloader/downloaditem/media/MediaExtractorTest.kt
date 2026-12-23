package ir.amirab.downloader.downloaditem.media

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import java.io.File
import java.net.InetSocketAddress
import java.nio.file.Files
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import com.sun.net.httpserver.HttpServer
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MediaExtractorTest {
    private val dir: File = Files.createTempDirectory("media-test").toFile()
    private val files = mutableMapOf<String, ByteArray>()
    private var requests = 0
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { exchange ->
            requests++
            val body = files[exchange.requestURI.path]
            exchange.sendResponseHeaders(if (body == null) 404 else 200, (body?.size ?: -1).toLong())
            body?.let { exchange.responseBody.write(it) }
            exchange.close()
        }
        start()
    }
    private val base get() = "http://127.0.0.1:${server.address.port}"

    @AfterTest
    fun cleanUp() {
        server.stop(0)
        dir.deleteRecursively()
    }

    private fun sha256(data: ByteArray) =
        MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }

    private fun tools() = MediaTools(dir.resolve("tools"), lazy { OkHttpClient() }, managed = true)

    @Test
    fun parsesPublishedChecksums() {
        val a = "a".repeat(64)
        val b = "B".repeat(64)
        assertEquals(b.lowercase(), MediaTools.parseChecksum("$a  yt-dlp\n$b *yt-dlp.exe\n", "yt-dlp.exe"))
        assertEquals(b.lowercase(), MediaTools.parseChecksum("Algorithm : SHA256\nHash : $b\nPath : C:\\x.zip", "x.zip"))
        assertNull(MediaTools.parseChecksum("$a  one\n$b  two\n", "three"))
    }

    @Test
    fun installsOnlyExpectedFilesAndUpdatesThem(): Unit = runBlocking {
        fun publish(content: String) {
            val zip = java.io.ByteArrayOutputStream().also { out ->
                ZipOutputStream(out).use {
                    for (name in listOf("../../evil.exe", "x/bin/tool.exe", "x/readme.txt")) {
                        it.putNextEntry(ZipEntry(name)); it.write(content.toByteArray()); it.closeEntry()
                    }
                }
            }.toByteArray()
            files["/tool.zip"] = zip
            files["/sums"] = "${sha256(zip)}  tool.zip\n".toByteArray()
        }

        val tool = MediaTool("tool", "$base/tool.zip", "$base/sums", listOf("tool.exe"), updateInterval = 1000)
        publish("v1")
        val file = assertNotNull(tools().get(tool))
        assertEquals("v1", file.readText())
        assertEquals(setOf("tool.exe", "checksum.txt"), file.parentFile.list()!!.toSet())

        val before = requests
        tools().get(tool)
        assertEquals(before, requests, "must not check again before the interval")

        publish("v2")
        file.parentFile.resolve("checksum.txt").setLastModified(0)
        assertEquals("v2", tools().get(tool)!!.readText())

        // no internet: keep using the old one
        files.clear()
        file.parentFile.resolve("checksum.txt").setLastModified(0)
        assertEquals("v2", tools().get(tool)!!.readText())
    }

    @Test
    fun rejectsWrongChecksum(): Unit = runBlocking {
        files["/yt.exe"] = "bad".toByteArray()
        files["/sums"] = "${"0".repeat(64)}  yt.exe".toByteArray()
        val tool = MediaTool("yt", "$base/yt.exe", "$base/sums")
        assertFailsWith<MediaExtractorException> { tools().get(tool) }
        assertContentEquals(emptyArray(), dir.resolve("tools/yt").list())
    }

    /** needs yt-dlp and ffmpeg in the PATH, and the url of a video that has separate audio */
    @Test
    fun downloadsPausesAndResumes(): Unit = runBlocking {
        val url = System.getenv("FLIX_TEST_MEDIA_URL") ?: return@runBlocking
        val extractor = YtDlpMediaExtractor(MediaTools(dir, lazy { OkHttpClient() }, managed = false))
        val work = dir.resolve("work مجلد")
        fun request(quality: MediaQuality, limit: Long = 0) = MediaDownloadRequest(url, quality, work, 4, limit)

        assertEquals("video", extractor.probe(url, MediaQuality.P1080).title)

        val seen = mutableListOf<MediaProgress>()
        val job = launch { extractor.download(request(MediaQuality.P720, 5_000_000)) { synchronized(seen) { seen += it } } }
        while (synchronized(seen) { seen.none { it is MediaProgress.Downloading && it.downloaded > 8_000_000 } }) delay(50)
        val started = System.currentTimeMillis()
        job.cancelAndJoin()
        assertTrue(System.currentTimeMillis() - started < 6_000, "pause is slow")
        assertTrue(ProcessHandle.current().descendants().noneMatch { it.isAlive }, "yt-dlp is still running")
        val partial = work.listFiles()!!.sumOf { it.length() }
        assertTrue(partial > 7_000_000, "nothing is kept for resume: $partial")

        val progress = mutableListOf<MediaProgress>()
        val file = extractor.download(request(MediaQuality.P720)) { synchronized(progress) { progress += it } }
        assertEquals("media.mp4", file.name)
        assertTrue(file.length() > partial)
        val first = progress.filterIsInstance<MediaProgress.Downloading>().first().downloaded
        println("partial=$partial first progress after resume=$first final=${file.length()}")
        assertTrue(first > partial / 2, "it started from the beginning")
        assertTrue(MediaProgress.Processing in progress)

        work.deleteRecursively()
        assertEquals("media.mp3", extractor.download(request(MediaQuality.AudioMp3)) {}.name)

        val error = assertFailsWith<MediaExtractorException> {
            extractor.download(request(MediaQuality.Best).copy(link = "$base/missing")) {}
        }
        println("error=${error.message}")
    }
}
