package com.example.localgallery.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun LocalGalleryTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (isDark) {
        darkColorScheme(
            surface = Color(0xFF0D0E11),
            surfaceVariant = Color(0xFF1A1C20),
            primary = Color(0xFFE8EAED),
            onPrimary = Color(0xFF202124),
            outline = Color(0xFF3C4043),
        )
    } else {
        lightColorScheme(
            surface = Color(0xFFF8F9FA),
            surfaceVariant = Color(0xFFE9ECEF),
            primary = Color(0xFF202124),
            onPrimary = Color(0xFFFFFFFF),
            outline = Color(0xFFDADCE0),
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LocalGalleryTypography,
        content = content
    )
}