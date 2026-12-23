package com.example.localgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMediaRequest
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesDataStore
import com.example.localgallery.repository.ImageRepository
import com.example.localgallery.theme.LocalGalleryTheme
import com.example.localgallery.ui.GalleryScreen
import com.example.localgallery.ui.ZoomableImageScreen
import com.example.localgallery.ui.shareImage
import com.example.localgallery.model.ImageItem

class MainActivity : ComponentActivity() {

    private val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val context = this
        val dataStore = context.preferencesDataStore(name = "gallery_settings")
        val repository = ImageRepository(context)

        setContent {
            val pickMedia = rememberLauncherForActivityResult(PickVisualMedia()) { uris ->
                uris?.let { repository.addImages(it) }
            }

            val isDark by dataStore.data.map { it[IS_DARK_MODE] ?: false }.collectAsState(initial = false)

            var selectedImage by remember { mutableStateOf<ImageItem?>(null) }
            var showZoom by remember { mutableStateOf(false) }

            LocalGalleryTheme(isDark = isDark) {
                if (showZoom && selectedImage != null) {
                    ZoomableImageScreen(
                        item = selectedImage!!,
                        onBack = {
                            showZoom = false
                            selectedImage = null
                        },
                        onShare = {
                            shareImage(context, selectedImage!!.uri)
                        }
                    )
                } else {
                    GalleryScreen(
                        images = repository.images,
                        onImageClick = { item ->
                            selectedImage = item
                            showZoom = true
                        },
                        onThemeToggle = {
                            dataStore.edit { prefs ->
                                prefs[IS_DARK_MODE] = !(prefs[IS_DARK_MODE] ?: false)
                            }
                        },
                        onPickMedia = {
                            pickMedia.launch(
                                PickVisualMediaRequest.Builder()
                                    .setMediaType(PickVisualMedia.ImageOnly)
                                    .build()
                            )
                        }
                    )
                }
            }
        }
    }
}