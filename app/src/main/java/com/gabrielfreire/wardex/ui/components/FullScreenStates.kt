package com.gabrielfreire.wardex.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Carregamento de tela cheia, com uma [message] explicando o que está sendo carregado. */
@Composable
fun FullScreenLoading(
    message: String,
    modifier: Modifier = Modifier,
) {
    CenteredColumn(modifier) {
        CircularProgressIndicator()
        Text(text = message, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Mensagem de tela cheia, com botão de tentar novamente quando [onRetry] não é nulo. */
@Composable
fun FullScreenMessage(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    CenteredColumn(modifier) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (onRetry != null) {
            Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
        }
    }
}

/** Centraliza o conteúdo e rola se não couber (telas pequenas ou fonte grande). */
@Composable
private fun CenteredColumn(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
    ) {
        content()
    }
}

@PreviewThemes
@Composable
private fun FullScreenLoadingPreview() {
    WardexPreview { FullScreenLoading(stringResource(R.string.champions_loading)) }
}

@PreviewThemes
@Composable
private fun FullScreenMessageWithRetryPreview() {
    WardexPreview {
        FullScreenMessage(message = stringResource(R.string.error_no_connection), onRetry = {})
    }
}

@PreviewThemes
@Composable
private fun FullScreenMessagePreview() {
    WardexPreview { FullScreenMessage(message = stringResource(R.string.champions_empty)) }
}
