package com.gabrielfreire.wardex.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.ChampionRatings
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

private const val MAX_RATING = 10f
private val LabelWidth = 96.dp

/** Notas de ataque, defesa, magia e dificuldade (0 a 10), em barras. */
@Composable
fun RatingBars(
    ratings: ChampionRatings,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        RatingBar(stringResource(R.string.detail_rating_attack), ratings.attack)
        RatingBar(stringResource(R.string.detail_rating_defense), ratings.defense)
        RatingBar(stringResource(R.string.detail_rating_magic), ratings.magic)
        RatingBar(stringResource(R.string.detail_rating_difficulty), ratings.difficulty)
    }
}

@Composable
private fun RatingBar(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.detail_rating_value, label, value)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        // O leitor de tela lê "Ataque: 3 de 10" em vez do rótulo e da barra separados.
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(LabelWidth),
        )
        LinearProgressIndicator(
            progress = { value / MAX_RATING },
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .padding(start = 12.dp)
                .width(24.dp),
        )
    }
}

@PreviewThemes
@Composable
private fun RatingBarsPreview() {
    WardexPreview {
        RatingBars(PreviewData.detail.ratings, Modifier.padding(16.dp))
    }
}
