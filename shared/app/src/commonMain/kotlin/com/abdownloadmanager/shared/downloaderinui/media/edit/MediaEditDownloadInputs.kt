package com.abdownloadmanager.shared.downloaderinui.media.edit

import com.abdownloadmanager.resources.Res
import com.abdownloadmanager.shared.downloaderinui.DownloadSize
import com.abdownloadmanager.shared.downloaderinui.LinkCheckerFactory
import com.abdownloadmanager.shared.downloaderinui.edit.DownloadConflictDetector
import com.abdownloadmanager.shared.downloaderinui.edit.EditDownloadCheckerFactory
import com.abdownloadmanager.shared.downloaderinui.edit.EditDownloadInputs
import ir.amirab.downloader.downloaditem.media.MediaDownloadCredentials
import com.abdownloadmanager.shared.downloaderinui.media.MediaLinkChecker
import ir.amirab.downloader.downloaditem.media.MediaInfo
import com.abdownloadmanager.shared.downloaderinui.media.MediaItemToCredentialMapper
import com.abdownloadmanager.shared.ui.configurable.item.FileChecksumConfigurable
import com.abdownloadmanager.shared.ui.configurable.item.EnumConfigurable
import com.abdownloadmanager.shared.ui.configurable.item.IntConfigurable
import com.abdownloadmanager.shared.ui.configurable.item.ToggleableSpeedLimitConfigurable
import com.abdownloadmanager.shared.ui.configurable.item.StringConfigurable
import com.abdownloadmanager.shared.util.EmptyStringSource
import com.abdownloadmanager.shared.util.SizeAndSpeedUnitProvider
import com.abdownloadmanager.shared.util.ThreadCountLimitation
import com.abdownloadmanager.shared.util.FileChecksum
import com.abdownloadmanager.shared.util.convertPositiveSpeedToHumanReadable
import ir.amirab.downloader.downloaditem.DownloadJobExtraConfig
import ir.amirab.downloader.downloaditem.media.MediaDownloadItem
import ir.amirab.downloader.downloaditem.media.MediaQuality
import ir.amirab.util.compose.StringSource
import ir.amirab.util.compose.asStringSource
import ir.amirab.util.compose.asStringSourceWithARgs
import ir.amirab.util.flow.mapTwoWayStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MediaEditDownloadInputs(
    currentDownloadItem: MutableStateFlow<MediaDownloadItem>,
    editedDownloadItem: MutableStateFlow<MediaDownloadItem>,
    mapper: MediaItemToCredentialMapper,
    conflictDetector: DownloadConflictDetector,
    linkCheckerFactory: LinkCheckerFactory<MediaDownloadCredentials, MediaInfo, DownloadSize.Bytes, MediaLinkChecker>,
    editDownloadCheckerFactory: EditDownloadCheckerFactory<MediaDownloadItem, MediaDownloadCredentials, MediaInfo, DownloadSize.Bytes, MediaLinkChecker>,
    scope: CoroutineScope,
    private val sizeAndSpeedUnitProvider: SizeAndSpeedUnitProvider,
) : EditDownloadInputs<
        MediaDownloadItem,
        MediaDownloadCredentials,
        MediaInfo,
        DownloadSize.Bytes,
        MediaLinkChecker,
        MediaItemToCredentialMapper
        >(
    currentDownloadItem,
    editedDownloadItem,
    mapper = mapper,
    scope = scope,
    conflictDetector = conflictDetector,
    linkCheckerFactory = linkCheckerFactory,
    editDownloadCheckerFactory = editDownloadCheckerFactory,
) {

    override val configurableList = listOf(
        EnumConfigurable(
            title = Res.string.video_quality.asStringSource(),
            description = Res.string.video_quality_description.asStringSource(),
            backedBy = editedDownloadItem.mapTwoWayStateFlow(
                map = { MediaQuality.fromId(it.quality) },
                // the file type is different for audio
                unMap = { copy(quality = it.id, name = MediaLinkChecker.withExtensionOf(name, it)) }
            ),
            possibleValues = MediaQuality.entriesWith(MediaQuality.fromId(currentDownloadItem.value.quality)),
            itemTitle = { it.title.asStringSource() },
        ),
        ToggleableSpeedLimitConfigurable(
            Res.string.download_item_settings_speed_limit.asStringSource(),
            Res.string.download_item_settings_speed_limit_description.asStringSource(),
            backedBy = editedDownloadItem.mapTwoWayStateFlow(
                map = {
                    it.speedLimit
                },
                unMap = {
                    copy(speedLimit = it)
                }
            ),
            describe = {
                if (it == 0L) Res.string.unlimited.asStringSource()
                else convertPositiveSpeedToHumanReadable(it, sizeAndSpeedUnitProvider.speedUnit.value).asStringSource()
            }
        ),
        FileChecksumConfigurable(
            Res.string.download_item_settings_file_checksum.asStringSource(),
            Res.string.download_item_settings_file_checksum_description.asStringSource(),
            backedBy = editedDownloadItem.mapTwoWayStateFlow(
                map = {
                    it.fileChecksum?.let {
                        runCatching {
                            FileChecksum.fromString(it)
                        }.onFailure {
                            println(it.printStackTrace())
                        }.getOrNull()
                    }
                },
                unMap = {
                    copy(fileChecksum = it?.toString())
                }
            ),
            describe = { EmptyStringSource }
        ),
        IntConfigurable(
            Res.string.settings_download_thread_count.asStringSource(),
            Res.string.settings_download_thread_count_description.asStringSource(),
            backedBy = editedDownloadItem.mapTwoWayStateFlow(
                map = {
                    it.preferredConnectionCount ?: 0
                },
                unMap = {
                    copy(
                        preferredConnectionCount = it.takeIf { it >= 1 }
                    )
                }
            ),
            range = 0..ThreadCountLimitation.MAX_ALLOWED_THREAD_COUNT,
            describe = {
                if (it == 0) Res.string.use_global_settings.asStringSource()
                else Res.string.download_item_settings_thread_count_describe
                    .asStringSourceWithARgs(
                        Res.string.download_item_settings_thread_count_describe_createArgs(
                            count = it.toString()
                        )
                    )
            }
        ),
        StringConfigurable(
            Res.string.download_item_settings_download_page.asStringSource(),
            Res.string.download_item_settings_download_page_description.asStringSource(),
            backedBy = credentials.mapTwoWayStateFlow(
                map = {
                    it.downloadPage.orEmpty()
                },
                unMap = {
                    copy(downloadPage = it.takeIf { it.isNotEmpty() })
                }
            ),
            describe = {
                EmptyStringSource
            }
        ),
    )
    override val downloadJobConfig: StateFlow<DownloadJobExtraConfig?> = MutableStateFlow(null)

    private fun MediaDownloadItem.applyOurChanges(edited: MediaDownloadItem) {
        // we don't change some of these properties, so I commented them

        link = edited.link
        downloadPage = edited.downloadPage
        quality = edited.quality
        headers = edited.headers
        isStream = edited.isStream

//        id = edited.id
        folder = edited.folder
        name = edited.name

        contentLength = edited.contentLength

//        dateAdded = edited.dateAdded
//        startTime = edited.startTime
//        completeTime = edited.completeTime
//        status = edited.status
        preferredConnectionCount = edited.preferredConnectionCount
        speedLimit = edited.speedLimit

        fileChecksum = edited.fileChecksum
    }

    override fun applyEditedItemTo(item: MediaDownloadItem) {
        val edited = editedDownloadItem.value
        item.applyOurChanges(edited)
    }

    override fun downloadSizeToStringSource(downloadSize: DownloadSize.Bytes): StringSource {
        return downloadSize.asStringSource(sizeAndSpeedUnitProvider.sizeUnit.value)
    }
}
