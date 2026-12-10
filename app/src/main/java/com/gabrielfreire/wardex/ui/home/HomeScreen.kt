package com.gabrielfreire.wardex.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.ui.home.components.HomeHeader
import com.gabrielfreire.wardex.ui.home.components.SectionCard
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewScreens
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Largura mínima de cada coluna de atalhos: 1 coluna em celulares, 2 ou mais em tablets e paisagem. */
private val SectionColumnMinWidth = 320.dp

const val HomeSectionsTestTag = "home_sections"

/** Ponto de entrada da tela inicial, ligado ao [HomeViewModel]. */
@Composable
fun HomeRoute(
    onSectionClick: (HomeSection) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val languageTag = LocalConfiguration.current.locales[0].toLanguageTag()
    LaunchedEffect(languageTag) { viewModel.onDeviceLanguageChange(languageTag) }
    HomeScreen(uiState = uiState, onSectionClick = onSectionClick, modifier = modifier)
}

/** Tela inicial: apresenta o app e leva a cada seção. */
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSectionClick: (HomeSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(SectionColumnMinWidth),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag(HomeSectionsTestTag),
        ) {
            fullWidthItem(key = "header") { HomeHeader(uiState.dataVersion) }
            fullWidthItem(key = "explore_title") {
                Text(
                    text = stringResource(R.string.home_explore),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
            }
            items(HomeSection.entries, key = { it.name }) { section ->
                SectionCard(
                    title = stringResource(section.title),
                    description = stringResource(section.description),
                    onClick = if (section.isAvailable) {
                        { onSectionClick(section) }
                    } else {
                        null
                    },
                    supportingText = section.supportingText(uiState),
                    imageUrl = section.imageUrl(uiState),
                )
            }
            fullWidthItem(key = "legal_notice") {
                Text(
                    text = stringResource(R.string.home_legal_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun HomeSection.supportingText(uiState: HomeUiState): String? = when (this) {
    HomeSection.CHAMPIONS -> uiState.championCount.takeIf { it > 0 }?.let { count ->
        pluralStringResource(R.plurals.home_section_champions_count, count, count)
    }
    HomeSection.ITEMS -> uiState.itemCount.takeIf { it > 0 }?.let { count ->
        pluralStringResource(R.plurals.home_section_items_count, count, count)
    }
    else -> null
}

private fun HomeSection.imageUrl(uiState: HomeUiState): String? = when (this) {
    HomeSection.CHAMPIONS -> uiState.featuredChampion?.images?.splash
    HomeSection.ITEMS -> uiState.featuredItem?.icon
    else -> null
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

/** Com dados salvos e na primeira abertura, ainda sem cache. */
private class HomeUiStatePreviewProvider : PreviewParameterProvider<HomeUiState> {
    override val values = sequenceOf(
        HomeUiState(
            dataVersion = "16.24.1",
            championCount = 172,
            featuredChampion = PreviewData.champions.first(),
            itemCount = 211,
            featuredItem = PreviewData.items.first(),
        ),
        HomeUiState(),
    )
}

@PreviewScreens
@Composable
private fun HomeScreenPreview(
    @PreviewParameter(HomeUiStatePreviewProvider::class) uiState: HomeUiState,
) {
    WardexPreview {
        HomeScreen(uiState = uiState, onSectionClick = {})
    }
}
