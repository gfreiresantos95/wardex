package com.gabrielfreire.wardex.ui.items.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Filtros por categoria. "Todos" corresponde a [selected] nulo. */
@Composable
fun ItemCategoryFilters(
    selected: ItemCategory?,
    onSelect: (ItemCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options: List<ItemCategory?> = listOf(null) + ItemCategory.entries
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        items(options, key = { it?.name ?: "all" }) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(stringResource(category?.label() ?: R.string.filter_all)) },
            )
        }
    }
}

@PreviewThemes
@Composable
private fun ItemCategoryFiltersPreview() {
    WardexPreview { ItemCategoryFilters(selected = ItemCategory.LEGENDARY, onSelect = {}) }
}
