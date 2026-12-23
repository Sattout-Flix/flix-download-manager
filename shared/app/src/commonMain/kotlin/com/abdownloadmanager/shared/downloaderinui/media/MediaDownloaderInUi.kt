package com.abdownloadmanager.shared.downloaderinui.media

import com.abdownloadmanager.shared.downloaderinui.BasicDownloadItem
import com.abdownloadmanager.shared.downloaderinui.DownloaderInUi
import com.abdownloadmanager.shared.downloaderinui.DownloadSize
import com.abdownloadmanager.shared.downloaderinui.edit.DownloadConflictDetector
import com.abdownloadmanager.shared.downloaderinui.media.add.MediaNewDownloadUIChecker
import com.abdownloadmanager.shared.downloaderinui.media.add.MediaNewDownloadInputs
import com.abdownloadmanager.shared.downloaderinui.media.edit.MediaEditDownloadChecker
import com.abdownloadmanager.shared.downloaderinui.media.edit.MediaEditDownloadInputs
import com.abdownloadmanager.shared.downloaderinui.edit.EditDownloadChecker
import com.abdownloadmanager.shared.util.SizeAndSpeedUnitProvider
import com.abdownloadmanager.shared.util.DownloadSystem
import ir.amirab.downloader.downloaditem.IDownloadCredentials
import ir.amirab.downloader.downloaditem.media.MediaDownloadCredentials
import ir.amirab.downloader.downloaditem.media.MediaDownloadItem
import ir.amirab.downloader.downloaditem.media.MediaDownloadJob
import ir.amirab.downloader.downloaditem.media.MediaDownloader
import ir.amirab.downloader.downloaditem.media.MediaInfo
import ir.amirab.downloader.downloaditem.media.IMediaCredentials
import ir.amirab.downloader.monitor.ProcessingDownloadItemFactoryInputs
import ir.amirab.downloader.monitor.ProcessingDownloadItemState
import ir.amirab.util.compose.StringSource
import ir.amirab.util.compose.asStringSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

class MediaDownloaderInUi(
    downloader: MediaDownloader,
    private val sizeAndSpeedUnitProvider: SizeAndSpeedUnitProvider,
) : DownloaderInUi<
        MediaDownloadCredentials,
        MediaInfo,
        DownloadSize.Bytes,
        MediaLinkChecker,
        MediaDownloadItem,
        MediaNewDownloadInputs,
        MediaEditDownloadInputs,
        MediaItemToCredentialMapper,
        MediaDownloadJob,
        MediaDownloader
        >(downloader) {
    override fun newDownloadUiChecker(
        initialCredentials: MediaDownloadCredentials,
        initialFolder: String,
        initialName: String,
        downloadSystem: DownloadSystem,
        scope: CoroutineScope
    ): MediaNewDownloadUIChecker {
        return MediaNewDownloadUIChecker(
            initCredentials = initialCredentials,
            linkCheckerFactory = this,
            initialFolder = initialFolder,
            initialName = initialName,
            downloadSystem = downloadSystem,
            scope = scope,
        )
    }

    override fun acceptDownloadCredentials(item: IDownloadCredentials): Boolean {
        return item is IMediaCredentials
    }

    override fun supportsThisLink(link: String): Boolean {
        return MediaSites.isKnownVideoLink(link)
    }

    override fun createMinimumCredentials(link: String): MediaDownloadCredentials {
        return MediaDownloadCredentials(link = link)
    }

    override fun createBareDownloadItem(
        credentials: MediaDownloadCredentials,
        basicDownloadItem: BasicDownloadItem
    ): MediaDownloadItem {
        return MediaDownloadItem(
            id = -1,
            link = credentials.link,
            downloadPage = credentials.downloadPage,
            quality = credentials.quality,
            headers = credentials.headers,
            isStream = credentials.isStream,
            folder = basicDownloadItem.folder,
            name = basicDownloadItem.name,
            contentLength = basicDownloadItem.contentLength,
            dateAdded = System.currentTimeMillis(),
            preferredConnectionCount = basicDownloadItem.preferredConnectionCount,
            speedLimit = basicDownloadItem.speedLimit,
            fileChecksum = basicDownloadItem.fileChecksum,
        )
    }

    override fun createProcessingDownloadItemState(
        props: ProcessingDownloadItemFactoryInputs<MediaDownloadJob>
    ): ProcessingDownloadItemState {
        return UiProcessingItemForMediaFactory.create(
            props,
        )
    }

    override val name: StringSource = "YouTube / Video".asStringSource()

    override fun createLinkChecker(initialCredentials: MediaDownloadCredentials): MediaLinkChecker {
        return MediaLinkChecker(
            credentials = initialCredentials,
            extractor = downloader.extractor
        )
    }

    override fun createEditDownloadChecker(
        currentDownloadItem: MutableStateFlow<MediaDownloadItem>,
        editedDownloadItem: MutableStateFlow<MediaDownloadItem>,
        linkChecker: MediaLinkChecker,
        conflictDetector: DownloadConflictDetector,
        scope: CoroutineScope
    ): EditDownloadChecker<MediaDownloadItem, MediaDownloadCredentials, MediaInfo, DownloadSize.Bytes, MediaLinkChecker> {
        return MediaEditDownloadChecker(
            currentDownloadItem = currentDownloadItem,
            editedDownloadItem = editedDownloadItem,
            linkChecker = linkChecker,
            conflictDetector = conflictDetector,
            scope = scope,
        )
    }

    override fun createNewDownloadInputs(
        initialCredentials: MediaDownloadCredentials,
        initialFolder: String,
        initialName: String,
        downloadSystem: DownloadSystem,
        scope: CoroutineScope
    ): MediaNewDownloadInputs {
        return MediaNewDownloadInputs(
            newDownloadUiChecker(
                initialCredentials = initialCredentials,
                initialFolder = initialFolder,
                initialName = initialName,
                downloadSystem = downloadSystem,
                scope = scope,
            ),
            sizeAndSpeedUnitProvider,
            scope,
        )
    }

    override fun createEditDownloadInputs(
        currentDownloadItem: MutableStateFlow<MediaDownloadItem>,
        editedDownloadItem: MutableStateFlow<MediaDownloadItem>,
        conflictDetector: DownloadConflictDetector,
        scope: CoroutineScope
    ): MediaEditDownloadInputs {
        return MediaEditDownloadInputs(
            currentDownloadItem = currentDownloadItem,
            editedDownloadItem = editedDownloadItem,
            mapper = MediaItemToCredentialMapper(),
            conflictDetector = conflictDetector,
            scope = scope,
            linkCheckerFactory = this,
            editDownloadCheckerFactory = this,
            sizeAndSpeedUnitProvider = sizeAndSpeedUnitProvider,
        )
    }
}

