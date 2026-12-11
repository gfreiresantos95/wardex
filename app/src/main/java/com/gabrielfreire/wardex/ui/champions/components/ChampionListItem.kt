package com.gabrielfreire.wardex.ui.champions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.ui.components.TagLabel
import com.gabrielfreire.wardex.ui.components.capitalizedTitle
import com.gabrielfreire.wardex.ui.components.tagLabel
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Item da lista vertical: ícone, nome, título, classes e dificuldade. Abre o detalhe ao ser tocado. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChampionListItem(
    champion: Champion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .padding(12.dp)
                .semantics(mergeDescendants = true) {},
        ) {
            AsyncImage(
                model = champion.images.icon,
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = champion.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = champion.title.capitalizedTitle(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    champion.tags.forEach { TagLabel(tagLabel(it)) }
                    Text(
                        text = stringResource(R.string.champions_difficulty, champion.difficulty),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@PreviewThemes
@Composable
private fun ChampionListItemPreview() {
    WardexPreview {
        ChampionListItem(PreviewData.list.first(), onClick = {}, modifier = Modifier.padding(16.dp))
    }
}

@PreviewThemes
@Composable
private fun ChampionListItemLongTextPreview() {
    WardexPreview {
        ChampionListItem(PreviewData.list.last(), onClick = {}, modifier = Modifier.padding(16.dp))
    }
}
