package com.abdownloadmanager.shared.downloaderinui.media

import com.abdownloadmanager.shared.downloaderinui.CredentialAndItemMapper
import ir.amirab.downloader.downloaditem.media.MediaDownloadCredentials
import ir.amirab.downloader.downloaditem.media.MediaDownloadItem

class MediaItemToCredentialMapper : CredentialAndItemMapper<MediaDownloadCredentials, MediaDownloadItem> {
    override fun itemToCredentials(item: MediaDownloadItem) = MediaDownloadCredentials(
        link = item.link,
        downloadPage = item.downloadPage,
        quality = item.quality,
        headers = item.headers,
        isStream = item.isStream,
    )

    override fun appliedCredentialsToItem(item: MediaDownloadItem, credentials: MediaDownloadCredentials) =
        item.copy().withCredentials(credentials)

    override fun itemWithEditedName(item: MediaDownloadItem, name: String) = item.copy(name = name)

    override fun credentialsWithEditedLink(credentials: MediaDownloadCredentials, link: String) =
        credentials.copy(link = link)
}
