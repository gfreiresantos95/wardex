package com.gabrielfreire.wardex.ui.champions.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.ui.components.capitalizedTitle
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview
import com.gabrielfreire.wardex.ui.theme.Navy5

private const val SPLASH_ASPECT_RATIO = 16f / 9f

// Degradê sobre a arte: transparente até a metade, azul-marinho quase opaco embaixo, para o texto ficar legível.
private const val GRADIENT_START = 0.5f
private const val GRADIENT_END_ALPHA = 0.85f
private const val SUBTITLE_ALPHA = 0.85f
private val MaxPageWidth = 560.dp

/** Carrossel horizontal com a arte (splash) dos campeões em destaque. Tocar em uma página abre o detalhe. */
@Composable
fun ChampionCarousel(
    champions: List<Champion>,
    onChampionClick: (championId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { champions.size })
    Column(modifier = modifier.testTag(ChampionCarouselTestTag)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 12.dp,
            // Em telas largas as páginas não passam de MaxPageWidth, e as vizinhas ficam visíveis.
            pageSize = MaxWidthPageSize,
            key = { champions[it].id },
        ) { page ->
            CarouselCard(
                champion = champions[page],
                onClick = { onChampionClick(champions[page].id) },
                pageDescription = stringResource(R.string.champions_carousel_page, page + 1, champions.size),
            )
        }
        PageIndicator(
            pageCount = champions.size,
            currentPage = pagerState.currentPage,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 12.dp),
        )
    }
}

@Composable
private fun CarouselCard(
    champion: Champion,
    onClick: () -> Unit,
    pageDescription: String,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(SPLASH_ASPECT_RATIO)
            .semantics(mergeDescendants = true) { contentDescription = pageDescription },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = champion.images.splash,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Degradê para o texto ficar legível sobre qualquer arte.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            GRADIENT_START to Color.Transparent,
                            1f to Navy5.copy(alpha = GRADIENT_END_ALPHA)
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
            ) {
                Text(
                    text = champion.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = champion.title.capitalizedTitle(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = SUBTITLE_ALPHA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        repeat(pageCount) { index ->
            val color = if (index == currentPage) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape),
            )
        }
    }
}

private object MaxWidthPageSize : PageSize {
    override fun Density.calculateMainAxisPageSize(availableSpace: Int, pageSpacing: Int): Int =
        minOf(availableSpace, MaxPageWidth.roundToPx())
}

const val ChampionCarouselTestTag = "champion_carousel"

@PreviewThemes
@Composable
private fun ChampionCarouselPreview() {
    WardexPreview {
        ChampionCarousel(PreviewData.carousel, onChampionClick = {}, modifier = Modifier.padding(vertical = 16.dp))
    }
}

@PreviewThemes
@Composable
private fun PageIndicatorPreview() {
    WardexPreview {
        PageIndicator(pageCount = 5, currentPage = 2, modifier = Modifier.padding(16.dp))
    }
}
