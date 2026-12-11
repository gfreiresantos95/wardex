package com.gabrielfreire.wardex.ui.champions.components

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
import com.gabrielfreire.wardex.domain.model.ChampionClasses
import com.gabrielfreire.wardex.ui.components.tagLabel
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Filtros por classe do campeão. "Todos" corresponde a [selected] nulo. */
@Composable
fun ChampionClassFilters(
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options: List<String?> = listOf(null) + ChampionClasses
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        items(options, key = { it ?: "all" }) { championClass ->
            FilterChip(
                selected = championClass == selected,
                onClick = { onSelect(championClass) },
                label = { Text(championClass?.let { tagLabel(it) } ?: stringResource(R.string.filter_all)) },
            )
        }
    }
}

@PreviewThemes
@Composable
private fun ChampionClassFiltersPreview() {
    WardexPreview { ChampionClassFilters(selected = "Mage", onSelect = {}) }
}
