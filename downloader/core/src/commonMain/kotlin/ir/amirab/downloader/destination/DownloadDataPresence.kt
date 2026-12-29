package ir.amirab.downloader.destination

import java.io.File

object DownloadDataPresence {
    /**
     * An unfinished download can keep its data somewhere else than the output file:
     * in a ".part" file, or (video and HLS downloads) in its folder inside [downloadDataFolder].
     */
    fun isPresent(
        outputFile: File,
        id: Long,
        isCompleted: Boolean,
        downloadDataFolder: File,
    ): Boolean {
        if (outputFile.exists()) return true
        if (isCompleted) return false
        return IncompleteFileUtil.addIncompleteIndicator(outputFile, id).exists() ||
                downloadDataFolder.resolve(id.toString()).exists()
    }
}
