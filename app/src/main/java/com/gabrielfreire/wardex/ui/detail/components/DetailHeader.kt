package com.gabrielfreire.wardex.ui.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gabrielfreire.wardex.ui.components.capitalizedTitle
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview
import com.gabrielfreire.wardex.ui.theme.Navy5

private const val SPLASH_ASPECT_RATIO = 16f / 9f

// Mesmo degradê do carrossel: transparente até a metade e azul-marinho quase opaco embaixo.
private const val GRADIENT_START = 0.5f
private const val GRADIENT_END_ALPHA = 0.85f
private const val SUBTITLE_ALPHA = 0.85f

/** Arte do campeão com nome e título sobre um degradê. */
@Composable
fun DetailHeader(
    name: String,
    title: String,
    splash: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(SPLASH_ASPECT_RATIO),
    ) {
        AsyncImage(
            model = splash,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        GRADIENT_START to Color.Transparent,
                        1f to Navy5.copy(alpha = GRADIENT_END_ALPHA),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .semantics(mergeDescendants = true) { heading() },
        ) {
            Text(text = name, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(
                text = title.capitalizedTitle(),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = SUBTITLE_ALPHA),
            )
        }
    }
}

@PreviewThemes
@Composable
private fun DetailHeaderPreview() {
    WardexPreview {
        DetailHeader(
            name = PreviewData.detail.name,
            title = PreviewData.detail.title,
            splash = PreviewData.detail.splash
        )
    }
}
