package com.gabrielfreire.wardex.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.ChampionDetail
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.ui.components.FullScreenLoading
import com.gabrielfreire.wardex.ui.components.FullScreenMessage
import com.gabrielfreire.wardex.ui.components.TagLabel
import com.gabrielfreire.wardex.ui.components.fullScreenMessage
import com.gabrielfreire.wardex.ui.components.tagLabel
import com.gabrielfreire.wardex.ui.detail.components.AbilityItem
import com.gabrielfreire.wardex.ui.detail.components.DetailHeader
import com.gabrielfreire.wardex.ui.detail.components.RatingBars
import com.gabrielfreire.wardex.ui.detail.components.SkinCard
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewScreens
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Largura máxima do conteúdo: em tablets o texto não se estende pela tela toda. */
private val ContentMaxWidth = 840.dp

const val ChampionDetailListTestTag = "champion_detail_list"

/** Ponto de entrada da tela de detalhe, ligado ao [ChampionDetailViewModel]. */
@Composable
fun ChampionDetailRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChampionDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ChampionDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::load,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChampionDetailScreen(
    uiState: ChampionDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val title = (uiState as? ChampionDetailUiState.Content)?.detail?.name.orEmpty()
                    Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.detail_back),
                        )
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            ChampionDetailUiState.Loading ->
                FullScreenLoading(stringResource(R.string.detail_loading), contentModifier)
            is ChampionDetailUiState.Error ->
                FullScreenMessage(stringResource(uiState.reason.fullScreenMessage()), contentModifier, onRetry)
            is ChampionDetailUiState.Content -> DetailContent(uiState.detail, contentModifier)
        }
    }
}

@Composable
private fun DetailContent(
    detail: ChampionDetail,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = modifier.testTag(ChampionDetailListTestTag),
    ) {
        constrainedItem(key = "header") {
            DetailHeader(name = detail.name, title = detail.title, splash = detail.splash)
        }
        constrainedItem(key = "tags") { TagsRow(detail) }
        section(key = "ratings", title = { stringResource(R.string.detail_ratings) }) {
            RatingBars(detail.ratings, Modifier.padding(horizontal = 16.dp))
        }
        section(key = "lore", title = { stringResource(R.string.detail_lore) }) {
            Text(
                text = detail.lore,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        sectionTitle(key = "abilities_title") { stringResource(R.string.detail_abilities) }
        detail.abilities.forEach { ability ->
            constrainedItem(key = "ability_${ability.slot}") {
                AbilityItem(
                    ability = ability,
                    resource = detail.resource,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
        if (detail.skins.isNotEmpty()) {
            section(key = "skins", title = { stringResource(R.string.detail_skins) }) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(detail.skins, key = { it.num }) { SkinCard(it) }
                }
            }
        }
        tips(key = "ally_tips", tips = detail.allyTips) { stringResource(R.string.detail_ally_tips, detail.name) }
        tips(key = "enemy_tips", tips = detail.enemyTips) { stringResource(R.string.detail_enemy_tips, detail.name) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagsRow(
    detail: ChampionDetail,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
    ) {
        detail.tags.forEach { TagLabel(tagLabel(it)) }
        if (detail.resource.isNotBlank()) {
            Text(
                text = stringResource(R.string.detail_resource, detail.resource),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Item com a largura limitada a [ContentMaxWidth]. */
private fun LazyListScope.constrainedItem(key: String, content: @Composable () -> Unit) {
    item(key = key) {
        Column(
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth(),
        ) { content() }
    }
}

private fun LazyListScope.sectionTitle(key: String, title: @Composable () -> String) {
    constrainedItem(key) {
        Text(
            text = title(),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
                .semantics { heading() },
        )
    }
}

private fun LazyListScope.section(
    key: String,
    title: @Composable () -> String,
    content: @Composable () -> Unit,
) {
    sectionTitle("${key}_title", title)
    constrainedItem(key, content)
}

/** Lista de dicas com marcadores. Não aparece se a API não trouxer dicas. */
private fun LazyListScope.tips(
    key: String,
    tips: List<String>,
    title: @Composable () -> String,
) {
    if (tips.isEmpty()) return
    section(key, title) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            tips.forEach { tip ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("•", style = MaterialTheme.typography.bodyMedium)
                    Text(tip, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private class ChampionDetailUiStatePreviewProvider : PreviewParameterProvider<ChampionDetailUiState> {
    override val values = sequenceOf(
        ChampionDetailUiState.Content(PreviewData.detail),
        ChampionDetailUiState.Loading,
        ChampionDetailUiState.Error(FailureReason.NO_CONNECTION),
    )
}

@PreviewScreens
@Composable
private fun ChampionDetailScreenPreview(
    @PreviewParameter(ChampionDetailUiStatePreviewProvider::class) uiState: ChampionDetailUiState,
) {
    WardexPreview {
        ChampionDetailScreen(uiState = uiState, onBack = {}, onRetry = {})
    }
}
