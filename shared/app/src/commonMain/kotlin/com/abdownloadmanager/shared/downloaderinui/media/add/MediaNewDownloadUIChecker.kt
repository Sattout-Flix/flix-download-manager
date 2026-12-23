package com.abdownloadmanager.shared.downloaderinui.media.add

import com.abdownloadmanager.shared.downloaderinui.DownloadSize
import com.abdownloadmanager.shared.downloaderinui.add.NewDownloadUiChecker
import com.abdownloadmanager.shared.downloaderinui.LinkCheckerFactory
import ir.amirab.downloader.downloaditem.media.MediaDownloadCredentials
import com.abdownloadmanager.shared.downloaderinui.media.MediaLinkChecker
import ir.amirab.downloader.downloaditem.media.MediaInfo
import com.abdownloadmanager.shared.util.DownloadSystem
import kotlinx.coroutines.CoroutineScope

class MediaNewDownloadUIChecker(
    initCredentials: MediaDownloadCredentials,
    linkCheckerFactory: LinkCheckerFactory<MediaDownloadCredentials, MediaInfo, DownloadSize.Bytes, MediaLinkChecker>,
    initialFolder: String,
    initialName: String,
    downloadSystem: DownloadSystem,
    scope: CoroutineScope,
) : NewDownloadUiChecker<MediaDownloadCredentials, MediaInfo, DownloadSize.Bytes, MediaLinkChecker>(
    initialCredentials = initCredentials,
    linkCheckerFactory = linkCheckerFactory,
    initialFolder = initialFolder,
    initialName = initialName,
    downloadSystem = downloadSystem,
    scope = scope,
) {
}
