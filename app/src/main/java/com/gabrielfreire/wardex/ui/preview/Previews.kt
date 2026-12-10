package com.gabrielfreire.wardex.ui.preview

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.content.res.Configuration.UI_MODE_TYPE_NORMAL
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.gabrielfreire.wardex.ui.theme.WardexTheme

/** Preview de componente nos modos claro e escuro. */
@Preview(name = "Claro", showBackground = true)
@Preview(name = "Escuro", showBackground = true, uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL)
annotation class PreviewThemes

/**
 * Preview de tela: modos claro e escuro, fonte em 200% (acessibilidade) e tablet na horizontal
 * (para ver a grade com mais colunas).
 */
@PreviewThemes
@Preview(name = "Fonte 200%", showBackground = true, fontScale = 2f)
@Preview(name = "Tablet", showBackground = true, device = "spec:width=1280dp,height=800dp,dpi=240")
annotation class PreviewScreens

/**
 * Envolve o conteúdo de uma preview com o tema do app. Como a preview não acessa a internet,
 * as imagens do Coil aparecem como um bloco na cor `primaryContainer` do tema.
 */
@OptIn(ExperimentalCoilApi::class)
@Composable
fun WardexPreview(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    WardexTheme {
        val placeholder = ColorImage(MaterialTheme.colorScheme.primaryContainer.toArgb())
        CompositionLocalProvider(
            LocalAsyncImagePreviewHandler provides AsyncImagePreviewHandler { placeholder },
        ) {
            Surface(modifier = modifier, content = content)
        }
    }
}
