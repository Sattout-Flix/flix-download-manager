package ir.amirab.downloader.downloaditem.media

import arrow.core.Option
import arrow.core.getOrElse
import ir.amirab.downloader.downloaditem.IDownloadCredentials
import ir.amirab.util.HttpUrlUtils
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

interface IMediaCredentials : IDownloadCredentials {
    /** see [MediaQuality.id] */
    val quality: String

    /** see [MediaSource.headers] */
    val headers: Map<String, String>?

    /** see [MediaSource.isStream] */
    val isStream: Boolean
}

fun IMediaCredentials.toMediaSource() = MediaSource(
    link = link,
    headers = headers,
    isStream = isStream,
)

@Serializable
@SerialName("media")
data class MediaDownloadCredentials(
    override val link: String,
    override val downloadPage: String? = null,
    override val quality: String = MediaQuality.Default.id,
    override val headers: Map<String, String>? = null,
    override val isStream: Boolean = false,
) : IMediaCredentials {
    override fun copy(link: Option<String>, downloadPage: Option<String?>): IDownloadCredentials {
        return copy(
            link = link.getOrElse { this.link },
            downloadPage = downloadPage.getOrElse { this.downloadPage },
        )
    }

    override fun validateCredentials() {
        require(HttpUrlUtils.isValidUrl(link)) { "invalid url" }
    }
}
