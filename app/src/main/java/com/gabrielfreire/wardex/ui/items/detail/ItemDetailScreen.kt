package com.gabrielfreire.wardex.ui.items.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.ui.components.BackNavigationIcon
import com.gabrielfreire.wardex.ui.components.BulletList
import com.gabrielfreire.wardex.ui.components.FullScreenLoading
import com.gabrielfreire.wardex.ui.components.FullScreenMessage
import com.gabrielfreire.wardex.ui.components.constrainedItem
import com.gabrielfreire.wardex.ui.components.section
import com.gabrielfreire.wardex.ui.items.detail.components.ItemDetailHeader
import com.gabrielfreire.wardex.ui.items.detail.components.ItemRecipeTree
import com.gabrielfreire.wardex.ui.items.detail.components.ItemRow
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewScreens
import com.gabrielfreire.wardex.ui.preview.WardexPreview

const val ItemDetailListTestTag = "item_detail_list"

/** Ponto de entrada do detalhe do item, ligado ao [ItemDetailViewModel]. */
@Composable
fun ItemDetailRoute(
    onItemClick: (itemId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItemDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ItemDetailScreen(uiState = uiState, onItemClick = onItemClick, onBack = onBack, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    uiState: ItemDetailUiState,
    onItemClick: (itemId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val title = (uiState as? ItemDetailUiState.Content)?.item?.name.orEmpty()
                    Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = { BackNavigationIcon(onBack) },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            ItemDetailUiState.Loading -> FullScreenLoading(stringResource(R.string.items_loading), contentModifier)
            ItemDetailUiState.NotFound ->
                FullScreenMessage(stringResource(R.string.item_detail_not_found), contentModifier)
            is ItemDetailUiState.Content -> DetailContent(uiState, onItemClick, contentModifier)
        }
    }
}

@Composable
private fun DetailContent(
    content: ItemDetailUiState.Content,
    onItemClick: (itemId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val item = content.item
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        modifier = modifier.testTag(ItemDetailListTestTag),
    ) {
        constrainedItem(key = "header") { ItemDetailHeader(item, Modifier.padding(horizontal = 16.dp)) }
        if (item.stats.isNotEmpty()) {
            section(key = "stats", title = { stringResource(R.string.item_detail_stats) }) {
                BulletList(item.stats, Modifier.padding(horizontal = 16.dp))
            }
        }
        if (item.effects.isNotEmpty()) {
            section(key = "effects", title = { stringResource(R.string.item_detail_effects) }) {
                Text(
                    text = item.effects,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        if (content.recipe.components.isNotEmpty()) {
            section(key = "recipe", title = { stringResource(R.string.item_detail_recipe) }) {
                ItemRecipeTree(content.recipe, onItemClick, Modifier.padding(horizontal = 16.dp))
            }
        }
        if (content.upgrades.isNotEmpty()) {
            section(key = "upgrades", title = { stringResource(R.string.item_detail_builds_into) }) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    content.upgrades.forEach { upgrade ->
                        ItemRow(item = upgrade, onClick = { onItemClick(upgrade.id) })
                    }
                }
            }
        }
    }
}

private class ItemDetailUiStatePreviewProvider : PreviewParameterProvider<ItemDetailUiState> {
    override val values = sequenceOf(
        ItemDetailUiState.Content(
            item = PreviewData.infinityEdge,
            recipe = PreviewData.infinityEdgeRecipe,
            upgrades = emptyList(),
        ),
        ItemDetailUiState.Loading,
        ItemDetailUiState.NotFound,
    )
}

@PreviewScreens
@Composable
private fun ItemDetailScreenPreview(
    @PreviewParameter(ItemDetailUiStatePreviewProvider::class) uiState: ItemDetailUiState,
) {
    WardexPreview {
        ItemDetailScreen(uiState = uiState, onItemClick = {}, onBack = {})
    }
}
