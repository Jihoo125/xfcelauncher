package com.jihoo125.xfcelauncher.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class FileEntry(
    val name: String,
    val uriString: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
    val mimeType: String,
    val isSafDocument: Boolean,
    val canWrite: Boolean = false
)
