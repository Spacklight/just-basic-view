package com.example.localgallery.repository

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.MutableStateFlow
import androidx.lifecycle.StateFlow
import com.example.localgallery.model.ImageItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ImageRepository(private val context: Context) {

    private val dataStore = context.preferencesDataStore(name = "gallery_settings")
    private val IMAGES_KEY = stringPreferencesKey("selected_image_uris")

    private val _images = MutableStateFlow<List<ImageItem>>(emptyList())
    val images: StateFlow<List<ImageItem>> = _images.asStateFlow()

    init {
        loadUris()
    }

    private fun loadUris() {
        CoroutineScope(Dispatchers.IO).launch {
            dataStore.data.collect { prefs ->
                val uriStrings = prefs[IMAGES_KEY]?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
                val uris = uriStrings.mapNotNull { Uri.parse(it) }
                _images.value = uris.map {
                    ImageItem(
                        uri = it,
                        displayName = it.lastPathSegment,
                        size = null,
                        dateAdded = null
                    )
                }
            }
        }
    }

    fun addImages(newUris: List<Uri>) {
        val currentUris = _images.value.map { it.uri }
        val merged = (currentUris + newUris).distinct()
        _images.value = merged.map {
            ImageItem(uri = it, displayName = it.lastPathSegment, size = null, dateAdded = null)
        }
        saveUris(merged)
    }

    fun removeImage(uri: Uri) {
        val updated = _images.value.filter { it.uri != uri }
        _images.value = updated
        saveUris(updated.map { it.uri })
    }

    private fun saveUris(uris: List<Uri>) {
        CoroutineScope(Dispatchers.IO).launch {
            dataStore.edit { prefs ->
                prefs[IMAGES_KEY] = uris.joinToString(",") { it.toString() }
            }
        }
    }
}