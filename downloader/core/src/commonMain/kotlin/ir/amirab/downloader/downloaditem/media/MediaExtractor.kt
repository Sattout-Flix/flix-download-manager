package ir.amirab.downloader.downloaditem.media

import ir.amirab.downloader.connection.IResponseInfo
import java.io.File

/**
 * Downloads videos from sites (YouTube, ...) whose media links can't be downloaded directly.
 * implementations are platform specific.
 */
interface MediaExtractor {
    /** fetch information about the media without downloading it */
    suspend fun probe(source: MediaSource, quality: MediaQuality): MediaInfo

    /**
     * Downloads into [MediaDownloadRequest.workingDirectory] and returns the final file.
     * Calling it again with the same directory continues the previous attempt.
     * Canceling the coroutine stops the download.
     */
    suspend fun download(
        request: MediaDownloadRequest,
        onProgress: (MediaProgress) -> Unit,
    ): File
}

/** where the media is */
data class MediaSource(
    val link: String,
    /** what the browser sends to [link] */
    val headers: Map<String, String>? = null,
    /** [link] is the playlist of a stream (HLS or DASH) and not a page that contains a video */
    val isStream: Boolean = false,
)

data class MediaDownloadRequest(
    val source: MediaSource,
    val quality: MediaQuality,
    val workingDirectory: File,
    val connectionCount: Int,
    /** bytes per second, 0 means unlimited */
    val speedLimit: Long,
)

sealed interface MediaProgress {
    /** the required tools are being downloaded (first use) */
    data class PreparingTools(val percent: Int?) : MediaProgress
    data class Downloading(val downloaded: Long, val total: Long?) : MediaProgress

    /** merging video and audio, or converting */
    data object Processing : MediaProgress
}

data class MediaInfo(
    val title: String,
    val duration: Double?,
    val size: Long?,
) : IResponseInfo {
    override val isSuccessFul: Boolean get() = true
    override val requiresAuth: Boolean get() = false
    override val requireBasicAuth: Boolean get() = false
    override val resumeSupport: Boolean get() = true
    override val isWebPage: Boolean get() = false
    override val unsuccessFullException: Throwable? get() = null
}

class MediaExtractorException(message: String, cause: Throwable? = null) : Exception(message, cause)
