package ir.amirab.downloader.downloaditem.media

import ir.amirab.downloader.destination.DestWriter
import ir.amirab.downloader.destination.DownloadDestination
import ir.amirab.downloader.part.DownloadPart
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * The [MediaExtractor] writes into [workingDirectory] by itself, we only move the result into its place
 */
class MediaDownloadDestination(
    outputFile: File,
    val workingDirectory: File,
) : DownloadDestination(outputFile) {
    @Volatile
    var resultFile: File? = null

    override fun onAllPartsCompleted(onProgressUpdate: (Int?) -> Unit) {
        val result = requireNotNull(resultFile) { "there is no downloaded file" }
        prepareDestinationFolder(outputFile)
        onProgressUpdate(null)
        Files.move(result.toPath(), outputFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
        super.onAllPartsCompleted(onProgressUpdate)
    }

    override fun cleanUpJunkFiles() {
        workingDirectory.deleteRecursively()
    }

    override fun getWriterFor(part: DownloadPart): DestWriter {
        throw UnsupportedOperationException("media downloads have no parts")
    }

    override fun canGetFileWriter(): Boolean = false
    override suspend fun prepareFile(onProgressUpdate: (Int?) -> Unit) {}
    override suspend fun isDownloadedPartsIsValid(): Boolean = true
    override fun flush() {}
}
