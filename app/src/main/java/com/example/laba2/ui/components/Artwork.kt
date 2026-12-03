package com.example.laba2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage

/**
 * Заглушка обложки: показывается, когда картинки нет, она ещё грузится
 * или загрузка завершилась ошибкой.
 */
@Composable
fun ArtworkPlaceholder(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Audiotrack,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.fillMaxSize(0.55f)
        )
    }
}

/**
 * Обложка трека/плейлиста с гарантированной заглушкой во всех состояниях:
 * пустой URL, загрузка, ошибка загрузки.
 */
@Composable
fun TrackArtwork(
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    val model = artworkUrl?.takeIf { it.isNotBlank() }

    if (model == null) {
        ArtworkPlaceholder(modifier = modifier, shape = shape)
        return
    }

    SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        modifier = modifier.clip(shape),
        contentScale = ContentScale.Crop,
        loading = { ArtworkPlaceholder(modifier = Modifier.fillMaxSize(), shape = shape) },
        error = { ArtworkPlaceholder(modifier = Modifier.fillMaxSize(), shape = shape) }
    )
}
