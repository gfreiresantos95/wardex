package com.gabrielfreire.wardex.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Botão de voltar da barra superior, usado no `navigationIcon` do `TopAppBar`. */
@Composable
fun BackNavigationIcon(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onBack, modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = stringResource(R.string.navigate_back),
        )
    }
}

@PreviewThemes
@Composable
private fun BackNavigationIconPreview() {
    WardexPreview { BackNavigationIcon(onBack = {}) }
}
