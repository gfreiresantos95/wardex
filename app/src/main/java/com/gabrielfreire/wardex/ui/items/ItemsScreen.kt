package com.gabrielfreire.wardex.ui.items

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.ui.components.BackNavigationIcon
import com.gabrielfreire.wardex.ui.components.FullScreenLoading
import com.gabrielfreire.wardex.ui.components.FullScreenMessage
import com.gabrielfreire.wardex.ui.components.RefreshErrorSnackbar
import com.gabrielfreire.wardex.ui.components.SearchField
import com.gabrielfreire.wardex.ui.components.fullScreenMessage
import com.gabrielfreire.wardex.ui.items.components.ItemCategoryFilters
import com.gabrielfreire.wardex.ui.items.components.ItemListItem
import com.gabrielfreire.wardex.ui.items.components.label
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewScreens
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Largura mínima de cada coluna: 1 coluna em celulares, 2 ou mais em tablets e paisagem. */
private val ListColumnMinWidth = 320.dp

const val ItemListTestTag = "item_list"

/** Ponto de entrada do catálogo de itens, ligado ao [ItemsViewModel]. */
@Composable
fun ItemsRoute(
    onItemClick: (itemId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItemsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val languageTag = LocalConfiguration.current.locales[0].toLanguageTag()
    LaunchedEffect(languageTag) { viewModel.onDeviceLanguageChange(languageTag) }
    ItemsScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onCategorySelect = viewModel::onCategorySelect,
        onRefresh = viewModel::refresh,
        onRefreshErrorDismiss = viewModel::dismissRefreshError,
        onItemClick = onItemClick,
        onBack = onBack,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemsScreen(
    uiState: ItemsUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (ItemCategory?) -> Unit,
    onRefresh: () -> Unit,
    onRefreshErrorDismiss: () -> Unit,
    onItemClick: (itemId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    RefreshErrorSnackbar(
        refreshError = (uiState as? ItemsUiState.Content)?.refreshError,
        snackbarHostState = snackbarHostState,
        onRetry = onRefresh,
        onDismiss = onRefreshErrorDismiss,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.items_title)) },
                navigationIcon = { BackNavigationIcon(onBack) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            ItemsUiState.Loading -> FullScreenLoading(stringResource(R.string.items_loading), contentModifier)
            ItemsUiState.Empty ->
                FullScreenMessage(stringResource(R.string.items_empty), contentModifier, onRefresh)
            is ItemsUiState.Error ->
                FullScreenMessage(stringResource(uiState.reason.fullScreenMessage()), contentModifier, onRefresh)
            is ItemsUiState.Content -> Column(modifier = contentModifier) {
                SearchField(
                    query = uiState.query,
                    onQueryChange = onQueryChange,
                    label = stringResource(R.string.items_search),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                ItemCategoryFilters(
                    selected = uiState.selectedCategory,
                    onSelect = onCategorySelect,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (uiState.sections.isEmpty()) {
                        FullScreenMessage(stringResource(R.string.items_no_results), Modifier.fillMaxSize())
                    } else {
                        ItemsGrid(uiState.sections, onItemClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemsGrid(
    sections: List<ItemSection>,
    onItemClick: (itemId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(ListColumnMinWidth),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag(ItemListTestTag),
    ) {
        sections.forEach { section ->
            fullWidthItem(key = "title_${section.category.name}") {
                Text(
                    text = stringResource(section.category.label()),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .semantics { heading() },
                )
            }
            items(section.items, key = { it.id }) { item ->
                ItemListItem(item = item, onClick = { onItemClick(item.id) })
            }
        }
    }
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

/** Previews da tela: conteúdo completo, filtrado sem resultado e os estados sem cache. */
private class ItemsUiStatePreviewProvider : PreviewParameterProvider<ItemsUiState> {
    private val sections = PreviewData.items
        .groupBy { it.category }
        .map { (category, items) -> ItemSection(category, items) }

    override val values = sequenceOf(
        ItemsUiState.Content(sections),
        ItemsUiState.Content(sections = emptyList(), query = "xyz", selectedCategory = ItemCategory.BOOTS),
        ItemsUiState.Loading,
        ItemsUiState.Error(FailureReason.NO_CONNECTION),
    )
}

@PreviewScreens
@Composable
private fun ItemsScreenPreview(
    @PreviewParameter(ItemsUiStatePreviewProvider::class) uiState: ItemsUiState,
) {
    WardexPreview {
        ItemsScreen(
            uiState = uiState,
            onQueryChange = {},
            onCategorySelect = {},
            onRefresh = {},
            onRefreshErrorDismiss = {},
            onItemClick = {},
            onBack = {},
        )
    }
}
