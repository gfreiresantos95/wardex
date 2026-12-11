package com.gabrielfreire.wardex.ui.champions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Alignment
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
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.ui.champions.components.ChampionCarousel
import com.gabrielfreire.wardex.ui.champions.components.ChampionClassFilters
import com.gabrielfreire.wardex.ui.champions.components.ChampionListItem
import com.gabrielfreire.wardex.ui.components.BackNavigationIcon
import com.gabrielfreire.wardex.ui.components.FullScreenLoading
import com.gabrielfreire.wardex.ui.components.FullScreenMessage
import com.gabrielfreire.wardex.ui.components.RefreshErrorSnackbar
import com.gabrielfreire.wardex.ui.components.SearchField
import com.gabrielfreire.wardex.ui.components.fullScreenMessage
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewScreens
import com.gabrielfreire.wardex.ui.preview.WardexPreview
import kotlinx.coroutines.flow.flowOf

/** Largura mínima de cada coluna da lista: 1 coluna em celulares, 2 ou mais em tablets e paisagem. */
private val ListColumnMinWidth = 320.dp

const val ChampionListTestTag = "champion_list"

/** Ponto de entrada da tela de campeões, ligado ao [ChampionsViewModel]. */
@Composable
fun ChampionsRoute(
    onChampionClick: (championId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChampionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val languageTag = LocalConfiguration.current.locales[0].toLanguageTag()
    LaunchedEffect(languageTag) { viewModel.onDeviceLanguageChange(languageTag) }
    ChampionsScreen(
        uiState = uiState,
        champions = viewModel.champions.collectAsLazyPagingItems(),
        onQueryChange = viewModel::onQueryChange,
        onClassSelect = viewModel::onClassSelect,
        onRefresh = viewModel::refresh,
        onRefreshErrorDismiss = viewModel::dismissRefreshError,
        onChampionClick = onChampionClick,
        onBack = onBack,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChampionsScreen(
    uiState: ChampionsUiState,
    champions: LazyPagingItems<Champion>,
    onQueryChange: (String) -> Unit,
    onClassSelect: (String?) -> Unit,
    onRefresh: () -> Unit,
    onRefreshErrorDismiss: () -> Unit,
    onChampionClick: (championId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    RefreshErrorSnackbar(
        refreshError = (uiState as? ChampionsUiState.Content)?.refreshError,
        snackbarHostState = snackbarHostState,
        onRetry = onRefresh,
        onDismiss = onRefreshErrorDismiss,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.champions_title)) },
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
            ChampionsUiState.Loading -> FullScreenLoading(stringResource(R.string.champions_loading), contentModifier)
            ChampionsUiState.Empty ->
                FullScreenMessage(stringResource(R.string.champions_empty), contentModifier, onRefresh)
            is ChampionsUiState.Error ->
                FullScreenMessage(stringResource(uiState.reason.fullScreenMessage()), contentModifier, onRefresh)
            is ChampionsUiState.Content -> Column(modifier = contentModifier) {
                SearchField(
                    query = uiState.query,
                    onQueryChange = onQueryChange,
                    label = stringResource(R.string.champions_search),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                ChampionClassFilters(
                    selected = uiState.selectedClass,
                    onSelect = onClassSelect,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    val results = uiState.searchResults
                    when {
                        results == null -> ChampionsGrid(uiState.carousel, champions, onChampionClick)
                        results.isEmpty() ->
                            FullScreenMessage(stringResource(R.string.champions_no_results), Modifier.fillMaxSize())
                        else -> SearchResultsGrid(results, onChampionClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChampionsGrid(
    carousel: List<Champion>,
    champions: LazyPagingItems<Champion>,
    onChampionClick: (championId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(ListColumnMinWidth),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag(ChampionListTestTag),
    ) {
        if (carousel.isNotEmpty()) {
            fullWidthItem(key = "featured_title") { SectionTitle(stringResource(R.string.champions_featured)) }
            fullWidthItem(key = "carousel") { ChampionCarousel(carousel, onChampionClick) }
        }
        if (champions.itemCount > 0) {
            fullWidthItem(key = "all_title") { SectionTitle(stringResource(R.string.champions_all_champions)) }
        }
        items(
            count = champions.itemCount,
            key = champions.itemKey { it.id },
        ) { index ->
            champions[index]?.let { champion ->
                ChampionListItem(
                    champion = champion,
                    onClick = { onChampionClick(champion.id) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        if (champions.loadState.append is LoadState.Loading) {
            fullWidthItem(key = "append_loading") {
                CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.CenterHorizontally)
                        .padding(16.dp),
                )
            }
        }
    }
}

/** Resultado da busca: todos os campeões que atendem ao filtro, sem carrossel nem paginação. */
@Composable
private fun SearchResultsGrid(
    results: List<Champion>,
    onChampionClick: (championId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(ListColumnMinWidth),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag(ChampionListTestTag),
    ) {
        items(results, key = { it.id }) { champion ->
            ChampionListItem(
                champion = champion,
                onClick = { onChampionClick(champion.id) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            .semantics { heading() },
    )
}

/** Previews da tela: cada uma recebe um estado e a lista paginada já carregada. */
private class ChampionsUiStatePreviewProvider : PreviewParameterProvider<ChampionsUiState> {
    override val values = sequenceOf(
        ChampionsUiState.Content(carousel = PreviewData.carousel),
        ChampionsUiState.Content(carousel = PreviewData.carousel, isRefreshing = true),
        ChampionsUiState.Content(
            carousel = PreviewData.carousel,
            query = "a",
            selectedClass = "Mage",
            searchResults = PreviewData.list.take(2),
        ),
        ChampionsUiState.Content(carousel = PreviewData.carousel, query = "xyz", searchResults = emptyList()),
        ChampionsUiState.Loading,
        ChampionsUiState.Error(FailureReason.NO_CONNECTION),
        ChampionsUiState.Empty,
    )
}

@PreviewScreens
@Composable
private fun ChampionsScreenPreview(
    @PreviewParameter(ChampionsUiStatePreviewProvider::class) uiState: ChampionsUiState,
) {
    WardexPreview {
        ChampionsScreen(
            uiState = uiState,
            champions = flowOf(PagingData.from(PreviewData.list)).collectAsLazyPagingItems(),
            onQueryChange = {},
            onClassSelect = {},
            onRefresh = {},
            onRefreshErrorDismiss = {},
            onChampionClick = {},
            onBack = {},
        )
    }
}
