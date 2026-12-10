package com.gabrielfreire.wardex.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Garante o contraste mínimo da WCAG 2.1 (AA) nos dois modos:
 * 4.5:1 para texto e 3:1 para componentes gráficos (indicadores, bordas, ícones).
 */
class ColorContrastTest {

    @Test
    fun `modo claro tem contraste suficiente`() = assertContrast("claro", LightColorScheme)

    @Test
    fun `modo escuro tem contraste suficiente`() = assertContrast("escuro", DarkColorScheme)

    private fun assertContrast(mode: String, scheme: ColorScheme) {
        val text = with(scheme) {
            listOf(
                "onBackground/background" to (onBackground to background),
                "onSurface/surface" to (onSurface to surface),
                "onSurfaceVariant/surface" to (onSurfaceVariant to surface),
                "onSurface/card" to (onSurface to surfaceContainerHighest),
                "onSurfaceVariant/card" to (onSurfaceVariant to surfaceContainerHighest),
                "onPrimary/primary" to (onPrimary to primary),
                "onPrimaryContainer/primaryContainer" to (onPrimaryContainer to primaryContainer),
                "onSecondary/secondary" to (onSecondary to secondary),
                "onSecondaryContainer/secondaryContainer" to (onSecondaryContainer to secondaryContainer),
                "onTertiary/tertiary" to (onTertiary to tertiary),
                "onError/error" to (onError to error),
                "inverseOnSurface/inverseSurface" to (inverseOnSurface to inverseSurface),
                "inversePrimary/inverseSurface" to (inversePrimary to inverseSurface),
            )
        }
        val graphics = with(scheme) {
            listOf(
                "primary/background" to (primary to background),
                "outline/background" to (outline to background),
            )
        }
        text.forEach { (name, pair) -> assertMinimum(mode, name, pair, TEXT_MINIMUM) }
        graphics.forEach { (name, pair) -> assertMinimum(mode, name, pair, GRAPHICS_MINIMUM) }
    }

    private fun assertMinimum(mode: String, name: String, pair: Pair<Color, Color>, minimum: Double) {
        val ratio = contrast(pair.first, pair.second)
        assertTrue("Modo $mode, $name: contraste %.2f abaixo de $minimum".format(ratio), ratio >= minimum)
    }

    private fun contrast(a: Color, b: Color): Double {
        val lighter = maxOf(a.luminance(), b.luminance())
        val darker = minOf(a.luminance(), b.luminance())
        return (lighter + LUMINANCE_OFFSET) / (darker + LUMINANCE_OFFSET)
    }

    private companion object {
        const val TEXT_MINIMUM = 4.5
        const val GRAPHICS_MINIMUM = 3.0
        const val LUMINANCE_OFFSET = 0.05
    }
}
