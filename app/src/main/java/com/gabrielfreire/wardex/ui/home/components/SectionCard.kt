package com.gabrielfreire.wardex.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview
import com.gabrielfreire.wardex.ui.theme.Navy5

private val MinCardHeight = 152.dp

// Degradê sobre a arte, mais forte que o do carrossel porque aqui o texto ocupa boa parte do cartão.
private const val GRADIENT_START_ALPHA = 0.35f
private const val GRADIENT_END_ALPHA = 0.9f
private const val SECONDARY_TEXT_ALPHA = 0.85f

/**
 * Atalho para uma seção do app na tela inicial.
 *
 * @param onClick nulo quando a seção ainda não existe: o cartão fica sem toque e mostra "Em breve".
 * @param supportingText linha de destaque acima da descrição (ex.: quantos campeões há).
 * @param imageUrl arte de fundo; sem ela, o cartão usa as cores do tema.
 */
@Composable
fun SectionCard(
    title: String,
    description: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    imageUrl: String? = null,
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .heightIn(min = MinCardHeight)
    if (onClick == null) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            modifier = cardModifier.semantics(mergeDescendants = true) {},
        ) {
            SectionText(title, description, supportingText, comingSoon = true, onImage = false)
        }
    } else {
        Card(onClick = onClick, modifier = cardModifier) {
            if (imageUrl == null) {
                SectionText(title, description, supportingText, comingSoon = false, onImage = false)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = MinCardHeight),
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Navy5.copy(alpha = GRADIENT_START_ALPHA),
                                    1f to Navy5.copy(alpha = GRADIENT_END_ALPHA),
                                ),
                            ),
                    )
                    SectionText(
                        title,
                        description,
                        supportingText,
                        comingSoon = false,
                        onImage = true,
                        modifier = Modifier.align(Alignment.BottomStart),
                    )
                }
            }
        }
    }
}

/** Textos do cartão. Sobre a arte ([onImage]) usam branco, a única exceção às cores do tema. */
@Composable
private fun SectionText(
    title: String,
    description: String,
    supportingText: String?,
    comingSoon: Boolean,
    onImage: Boolean,
    modifier: Modifier = Modifier,
) {
    val secondaryColor = if (onImage) {
        Color.White.copy(alpha = SECONDARY_TEXT_ALPHA)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = if (onImage) Color.White else Color.Unspecified,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (comingSoon) ComingSoonBadge()
        }
        if (supportingText != null) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelLarge,
                color = if (onImage) Color.White else MaterialTheme.colorScheme.primary,
            )
        }
        Text(text = description, style = MaterialTheme.typography.bodyMedium, color = secondaryColor)
    }
}

@Composable
private fun ComingSoonBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.home_coming_soon),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@PreviewThemes
@Composable
private fun SectionCardWithImagePreview() {
    WardexPreview {
        SectionCard(
            title = "Campeões",
            description = "História, habilidades, skins e dicas de cada campeão.",
            supportingText = "172 campeões",
            imageUrl = "https://example.com/splash.jpg",
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@PreviewThemes
@Composable
private fun SectionCardWithoutImagePreview() {
    WardexPreview {
        SectionCard(
            title = "Campeões",
            description = "História, habilidades, skins e dicas de cada campeão.",
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@PreviewThemes
@Composable
private fun SectionCardComingSoonPreview() {
    WardexPreview {
        SectionCard(
            title = "Feitiços de invocador",
            description = "Recarga e efeito de cada feitiço.",
            onClick = null,
            modifier = Modifier.padding(16.dp),
        )
    }
}
