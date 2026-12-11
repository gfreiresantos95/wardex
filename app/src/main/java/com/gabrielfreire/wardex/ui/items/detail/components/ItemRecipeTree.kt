package com.gabrielfreire.wardex.ui.items.detail.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.ItemRecipe
import com.gabrielfreire.wardex.ui.items.components.ItemIcon
import com.gabrielfreire.wardex.ui.items.components.goldLabel
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

private val IndentPerLevel = 24.dp
private val RowIconSize = 32.dp

/** Tamanho mínimo de área de toque recomendado pelo Material. */
private val MinTouchHeight = 48.dp

/**
 * Componentes do item em árvore: cada nível de receita fica mais recuado. O próprio item não aparece, só o
 * que é preciso para montá-lo. Tocar num componente abre o detalhe dele.
 */
@Composable
fun ItemRecipeTree(
    recipe: ItemRecipe,
    onItemClick: (itemId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        recipe.components.flattenWithDepth().forEach { (component, depth) ->
            ItemRow(
                item = component,
                onClick = { onItemClick(component.id) },
                modifier = Modifier.padding(start = IndentPerLevel * depth),
            )
        }
    }
}

/** Percorre a árvore em profundidade, guardando o nível de cada item (0 = componente direto). */
private fun List<ItemRecipe>.flattenWithDepth(depth: Int = 0): List<Pair<Item, Int>> =
    flatMap { node -> listOf(node.item to depth) + node.components.flattenWithDepth(depth + 1) }

/** Linha com ícone, nome e preço de um item, que abre o detalhe dele. */
@Composable
fun ItemRow(
    item: Item,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MinTouchHeight)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        ItemIcon(item.icon, size = RowIconSize)
        Text(
            text = item.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = goldLabel(item.gold.total),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@PreviewThemes
@Composable
private fun ItemRecipeTreePreview() {
    val nested = ItemRecipe(
        item = PreviewData.infinityEdge,
        components = listOf(
            ItemRecipe(
                item = PreviewData.items.first { it.id == "1038" },
                components = listOf(ItemRecipe(PreviewData.items.first { it.id == "1037" }, emptyList())),
            ),
            ItemRecipe(PreviewData.items.first { it.id == "1018" }, emptyList()),
        ),
    )
    WardexPreview { ItemRecipeTree(nested, onItemClick = {}, modifier = Modifier.padding(16.dp)) }
}

@PreviewThemes
@Composable
private fun ItemRowPreview() {
    WardexPreview { ItemRow(PreviewData.infinityEdge, onClick = {}, modifier = Modifier.padding(16.dp)) }
}
