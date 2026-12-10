package com.gabrielfreire.wardex.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Largura máxima do conteúdo das telas de detalhe: em tablets, o texto não se estende pela tela toda. */
private val ContentMaxWidth = 840.dp

/** Item de uma tela de detalhe com a largura limitada a [ContentMaxWidth]. */
fun LazyListScope.constrainedItem(key: String, content: @Composable () -> Unit) {
    item(key = key) {
        Column(
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth(),
        ) { content() }
    }
}

/** Título de seção de uma tela de detalhe, marcado como cabeçalho para o leitor de tela. */
fun LazyListScope.sectionTitle(key: String, title: @Composable () -> String) {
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

/** Seção de uma tela de detalhe: título e conteúdo, com as chaves `{key}_title` e `{key}`. */
fun LazyListScope.section(
    key: String,
    title: @Composable () -> String,
    content: @Composable () -> Unit,
) {
    sectionTitle("${key}_title", title)
    constrainedItem(key, content)
}

/** Lista de textos com marcadores. */
@Composable
fun BulletList(
    lines: List<String>,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        lines.forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("•", style = MaterialTheme.typography.bodyMedium)
                Text(line, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@PreviewThemes
@Composable
private fun BulletListPreview() {
    WardexPreview {
        BulletList(listOf("65 de Dano de Ataque", "25% de Chance de Acerto Crítico"), Modifier.padding(16.dp))
    }
}
