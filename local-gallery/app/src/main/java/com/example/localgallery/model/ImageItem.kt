package com.example.localgallery.model

import android.net.Uri

data class ImageItem(
    val uri: Uri,
    val displayName: String?,
    val size: Long?,
    val dateAdded: Long?
)