package com.gabrielfreire.wardex.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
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
import com.gabrielfreire.wardex.ui.components.FullScreenLoading
import com.gabrielfreire.wardex.ui.components.FullScreenMessage
import com.gabrielfreire.wardex.ui.components.fullScreenMessage
import com.gabrielfreire.wardex.ui.components.refreshMessage
import com.gabrielfreire.wardex.ui.home.components.ChampionCarousel
import com.gabrielfreire.wardex.ui.home.components.ChampionListItem
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewScreens
import com.gabrielfreire.wardex.ui.preview.WardexPreview
import kotlinx.coroutines.flow.flowOf

/** Largura mínima de cada coluna da lista: 1 coluna em celulares, 2 ou mais em tablets e paisagem. */
private val ListColumnMinWidth = 320.dp

const val ChampionListTestTag = "champion_list"

/** Ponto de entrada da tela principal, ligado ao [HomeViewModel]. */
@Composable
fun HomeRoute(
    onChampionClick: (championId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val languageTag = LocalConfiguration.current.locales[0].toLanguageTag()
    LaunchedEffect(languageTag) { viewModel.onDeviceLanguageChange(languageTag) }
    HomeScreen(
        uiState = uiState,
        champions = viewModel.champions.collectAsLazyPagingItems(),
        onRefresh = viewModel::refresh,
        onRefreshErrorDismiss = viewModel::dismissRefreshError,
        onChampionClick = onChampionClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    champions: LazyPagingItems<Champion>,
    onRefresh: () -> Unit,
    onRefreshErrorDismiss: () -> Unit,
    onChampionClick: (championId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    RefreshErrorSnackbar(uiState, snackbarHostState, onRefresh, onRefreshErrorDismiss)

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.home_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            HomeUiState.Loading -> FullScreenLoading(stringResource(R.string.home_loading), contentModifier)
            HomeUiState.Empty -> FullScreenMessage(stringResource(R.string.home_empty), contentModifier, onRefresh)
            is HomeUiState.Error ->
                FullScreenMessage(stringResource(uiState.reason.fullScreenMessage()), contentModifier, onRefresh)
            is HomeUiState.Content -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = contentModifier,
            ) {
                ChampionsGrid(uiState.carousel, champions, onChampionClick)
            }
        }
    }
}

/** Avisa por snackbar quando a atualização falha mas há dados salvos na tela. */
@Composable
private fun RefreshErrorSnackbar(
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val refreshError: FailureReason? = (uiState as? HomeUiState.Content)?.refreshError
    val resources = LocalResources.current
    val currentOnRetry by rememberUpdatedState(onRetry)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    LaunchedEffect(refreshError) {
        if (refreshError == null) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = resources.getString(refreshError.refreshMessage()),
            actionLabel = resources.getString(R.string.home_retry),
            duration = SnackbarDuration.Long,
        )
        currentOnDismiss()
        if (result == SnackbarResult.ActionPerformed) currentOnRetry()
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
            fullWidthItem(key = "featured_title") { SectionTitle(stringResource(R.string.home_featured)) }
            fullWidthItem(key = "carousel") { ChampionCarousel(carousel, onChampionClick) }
        }
        if (champions.itemCount > 0) {
            fullWidthItem(key = "all_title") { SectionTitle(stringResource(R.string.home_all_champions)) }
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
private class HomeUiStatePreviewProvider : PreviewParameterProvider<HomeUiState> {
    override val values = sequenceOf(
        HomeUiState.Content(carousel = PreviewData.carousel),
        HomeUiState.Content(carousel = PreviewData.carousel, isRefreshing = true),
        HomeUiState.Loading,
        HomeUiState.Error(FailureReason.NO_CONNECTION),
        HomeUiState.Empty,
    )
}

@PreviewScreens
@Composable
private fun HomeScreenPreview(
    @PreviewParameter(HomeUiStatePreviewProvider::class) uiState: HomeUiState,
) {
    WardexPreview {
        HomeScreen(
            uiState = uiState,
            champions = flowOf(PagingData.from(PreviewData.list)).collectAsLazyPagingItems(),
            onRefresh = {},
            onRefreshErrorDismiss = {},
            onChampionClick = {},
        )
    }
}
