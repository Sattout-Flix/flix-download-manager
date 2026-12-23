package ir.amirab.downloader.downloaditem.media

import ir.amirab.downloader.DownloadManager
import ir.amirab.downloader.Downloader
import ir.amirab.downloader.downloaditem.IDownloadItem
import kotlinx.serialization.KSerializer
import kotlin.reflect.KClass

class MediaDownloader(
    extractor: Lazy<MediaExtractor>,
) : Downloader<MediaDownloadItem, MediaDownloadJob, MediaDownloadCredentials> {
    val extractor: MediaExtractor by extractor

    override fun createJob(item: MediaDownloadItem, downloadManager: DownloadManager): MediaDownloadJob {
        return MediaDownloadJob(
            downloadItem = item,
            downloadManager = downloadManager,
            extractor = extractor,
        )
    }

    override fun accept(item: IDownloadItem): Boolean = item is MediaDownloadItem

    override val downloadItemClass: KClass<MediaDownloadItem> = MediaDownloadItem::class
    override val downloadCredentialsClass: KClass<MediaDownloadCredentials> = MediaDownloadCredentials::class
    override val downloadJobClass: KClass<MediaDownloadJob> = MediaDownloadJob::class
    override val downloadItemSerializer: KSerializer<MediaDownloadItem> = MediaDownloadItem.serializer()
    override val downloadCredentialsSerializer: KSerializer<MediaDownloadCredentials> =
        MediaDownloadCredentials.serializer()

    override fun convertToCredentials(item: MediaDownloadItem): MediaDownloadCredentials {
        return MediaDownloadCredentials(
            link = item.link,
            downloadPage = item.downloadPage,
            quality = item.quality,
        )
    }
}
