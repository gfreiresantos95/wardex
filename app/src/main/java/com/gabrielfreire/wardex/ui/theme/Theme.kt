package com.gabrielfreire.wardex.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Modo claro: azul-marinho como cor principal (botões, indicadores) e dourado escuro nos destaques.
 * O dourado claro do jogo não tem contraste suficiente sobre fundo claro, por isso aqui ele aparece
 * escurecido ([Gold40]) ou como fundo de etiqueta ([Gold90]).
 */
internal val LightColorScheme = lightColorScheme(
    primary = Navy30,
    onPrimary = Color.White,
    primaryContainer = Navy90,
    onPrimaryContainer = Navy10,
    secondary = Gold40,
    onSecondary = Color.White,
    secondaryContainer = Gold90,
    onSecondaryContainer = Gold10,
    tertiary = Navy40,
    onTertiary = Color.White,
    tertiaryContainer = Navy90,
    onTertiaryContainer = Navy10,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightBackground,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceTint = Navy30,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = Gold80,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceBright = LightBackground,
    surfaceDim = LightSurfaceDim,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
)

/** Modo escuro: fundo azul-marinho do jogo e dourado como cor principal. */
internal val DarkColorScheme = darkColorScheme(
    primary = Gold70,
    onPrimary = Gold20,
    primaryContainer = Gold30,
    onPrimaryContainer = Gold90,
    secondary = Navy80,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = Navy90,
    tertiary = Gold80,
    onTertiary = Gold20,
    tertiaryContainer = Gold30,
    onTertiaryContainer = Gold90,
    background = Navy10,
    onBackground = DarkOnBackground,
    surface = Navy10,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = Gold70,
    inverseSurface = DarkOnBackground,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = Navy30,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceBright = DarkSurfaceBright,
    surfaceDim = Navy10,
    surfaceContainerLowest = Navy5,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
)

/**
 * Tema do app. Não usa cores dinâmicas (Material You) de propósito: a identidade visual
 * azul-marinho e dourado deve ser a mesma em qualquer aparelho.
 */
@Composable
fun WardexTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
