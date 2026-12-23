package com.example.localgallery.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMediaRequest
import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.IntSize
import androidx.compose.ui.graphics.painter.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoOutlined
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.detectTapGestures
import androidx.compose.ui.unit.sp
import coil.compose.Coil
import coil.compose.ImageRequest
import coil.compose.rememberImagePainter
import coil.request.CachePolicy
import coil.request.Precision
import com.example.localgallery.R
import com.example.localgallery.model.ImageItem
import com.example.localgallery.repository.ImageRepository
import com.example.localgallery.theme.LocalGalleryTypography
import kotlinx.coroutines.flow.StateFlow

@Composable
fun GalleryScreen(
    images: StateFlow<List<ImageItem>>,
    onImageClick: (ImageItem) -> Unit,
    onThemeToggle: () -> Unit,
    onPickMedia: () -> Unit
) {
    val items by images.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            LocalGalleryTopAppBar(
                onThemeToggle = onThemeToggle,
                onPickMedia = onPickMedia
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            EmptyState(modifier = Modifier.padding(padding))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.padding(padding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items) { item ->
                    GalleryItem(
                        item = item,
                        onClick = { onImageClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun LocalGalleryTopAppBar(
    onThemeToggle: () -> Unit,
    onPickMedia: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "Local Gallery",
                style = LocalGalleryTypography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onPrimary
        ),
        actions = {
            IconButton(onClick = onThemeToggle) {
                Icon(
                    imageVector = Icons.Default.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            IconButton(onClick = onPickMedia) {
                Icon(
                    imageVector = Icons.Default.AddPhotoOutlined,
                    contentDescription = "Add photos",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    )
}

@Composable
fun GalleryItem(
    item: ImageItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 150)
    )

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

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(4.dp))
            .clipToBounds()
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clickable(
                interactionSource = interactionSource,
                onClick = onClick
            )
    ) {
        Image(
            painter = painter,
            contentDescription = item.displayName,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun EmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ImageNotSupported,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No images selected",
                style = LocalGalleryTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}