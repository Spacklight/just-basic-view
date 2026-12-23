package com.example.localgallery.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.IntSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.painterResource
import androidx.compose.ui.input.pointer.detectTapGestures
import androidx.compose.ui.input.pointer.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.Coil
import coil.compose.ImageRequest
import coil.compose.rememberImagePainter
import coil.request.CachePolicy
import coil.request.Precision
import com.example.localgallery.R
import com.example.localgallery.model.ImageItem
import com.example.localgallery.theme.LocalGalleryTypography
import androidx.compose.ui.gesture.transformable.rememberTransformableState

@Composable
fun ZoomableImageScreen(
    item: ImageItem,
    onBack: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val painter = rememberImagePainter(
        request = ImageRequest.Builder(context)
            .data(item.uri)
            .crossfade(true)
            .precision(Precision.EXACT)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .build(),
        imageLoader = Coil.imageLoader(context),
        placeholder = painterResource(id = R.drawable.ic_placeholder),
        error = painterResource(id = R.drawable.ic_placeholder)
    )

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var imageSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(item.uri) {
        scale = 1f
        offset = Offset.Zero
    }

    val state = rememberTransformableState()

    fun reset() {
        scale = 1f
        offset = Offset.Zero
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Image(
            painter = painter,
            contentDescription = item.displayName,
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size -> imageSize = size }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { reset() })
                    detectTransformGestures(state) { zoomChange, offsetChange, _ ->
                        val newScale = (scale * zoomChange).coerceIn(1f, 4f)
                        val maxTX = if (imageSize.width > 0) ((imageSize.width * newScale) - imageSize.width) / 2f else 0f
                        val maxTY = if (imageSize.height > 0) ((imageSize.height * newScale) - imageSize.height) / 2f else 0f

                        var proposedX = offset.x + offsetChange.x
                        var proposedY = offset.y + offsetChange.y

                        proposedX = proposedX.coerceIn(-maxTX, maxTX)
                        proposedY = proposedY.coerceIn(-maxTY, maxTY)

                        scale = newScale
                        offset = Offset(proposedX, proposedY)
                    }
                },
            contentScale = ContentScale.Fit
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(24.dp)
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                        ),
                        start = Alignment.TopCenter,
                        end = Alignment.BottomCenter
                    )
                )
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

fun shareImage(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share)))
}