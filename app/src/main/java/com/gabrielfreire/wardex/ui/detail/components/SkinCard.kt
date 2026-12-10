package com.gabrielfreire.wardex.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.Skin
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Proporção da arte de carregamento (308x560). */
private const val LOADING_ASPECT_RATIO = 308f / 560f
private val SkinCardWidth = 140.dp

/** Skin: arte vertical da tela de carregamento e nome. */
@Composable
fun SkinCard(
    skin: Skin,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .width(SkinCardWidth)
            .semantics(mergeDescendants = true) {},
    ) {
        AsyncImage(
            model = skin.loading,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(LOADING_ASPECT_RATIO)
                .clip(RoundedCornerShape(12.dp)),
        )
        Text(
            text = skin.name ?: stringResource(R.string.detail_skin_default),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewThemes
@Composable
private fun SkinCardPreview() {
    WardexPreview {
        SkinCard(PreviewData.detail.skins[1], Modifier.padding(16.dp))
    }
}
