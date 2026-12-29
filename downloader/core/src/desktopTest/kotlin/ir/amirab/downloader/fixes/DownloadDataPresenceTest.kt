package ir.amirab.downloader.fixes

import ir.amirab.downloader.destination.DownloadDataPresence
import ir.amirab.downloader.destination.IncompleteFileUtil
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DownloadDataPresenceTest {
    private val root: File = Files.createTempDirectory("presence-test").toFile()
    private val data = root.resolve("data")
    private val output = root.resolve("video.mp4")

    @AfterTest
    fun cleanUp() {
        root.deleteRecursively()
    }

    private fun isPresent(isCompleted: Boolean = false) =
        DownloadDataPresence.isPresent(output, 7, isCompleted, data)

    @Test
    fun nothingOnDisk() {
        assertFalse(isPresent())
        assertFalse(isPresent(isCompleted = true))
    }

    @Test
    fun partFileKeepsAnUnfinishedDownload() {
        IncompleteFileUtil.addIncompleteIndicator(output, 7).writeText("x")
        assertTrue(isPresent())
        assertFalse(isPresent(isCompleted = true))
    }

    @Test
    fun dataFolderKeepsAnUnfinishedDownload() {
        data.resolve("7").mkdirs()
        assertTrue(isPresent())
        assertFalse(isPresent(isCompleted = true))
    }

    @Test
    fun outputFile() {
        output.writeText("x")
        assertTrue(isPresent(isCompleted = true))
    }
}
