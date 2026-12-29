package com.abdownloadmanager.integration.model

import kotlinx.serialization.Serializable

/** a download that is running or waiting in its queue, shown by the browser extension */
@Serializable
data class ApiDownloadModel(
    val id: Long,
    val name: String,
    /** 0..100, null when the size is not known */
    val percent: Int?,
    /** downloaded bytes */
    val downloaded: Long,
    /** size in bytes, -1 when not known */
    val size: Long,
    val waiting: Boolean,
)
