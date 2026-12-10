package com.gabrielfreire.wardex.ui.items.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.ui.components.TagLabel
import com.gabrielfreire.wardex.ui.items.components.ItemIcon
import com.gabrielfreire.wardex.ui.items.components.formatGold
import com.gabrielfreire.wardex.ui.items.components.label
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

private val IconSize = 64.dp

/** Topo do detalhe: ícone, nome, categoria, resumo e os três preços (total, combinação e venda). */
@Composable
fun ItemDetailHeader(
    item: Item,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ItemIcon(item.icon, size = IconSize)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = item.name, style = MaterialTheme.typography.headlineSmall)
                TagLabel(stringResource(item.category.label()))
            }
        }
        if (item.plaintext.isNotEmpty()) {
            Text(
                text = item.plaintext,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Price(stringResource(R.string.item_detail_total_price), item.gold.total)
            if (item.gold.base != item.gold.total) {
                Price(stringResource(R.string.item_detail_combine_price), item.gold.base)
            }
            Price(stringResource(R.string.item_detail_sell_price), item.gold.sell)
        }
    }
}

/** Um preço com o rótulo acima; lido como um só texto pelo leitor de tela ("Custo total, 3.450"). */
@Composable
private fun Price(
    label: String,
    amount: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = formatGold(amount),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@PreviewThemes
@Composable
private fun ItemDetailHeaderPreview() {
    WardexPreview { ItemDetailHeader(PreviewData.infinityEdge, Modifier.padding(16.dp)) }
}
