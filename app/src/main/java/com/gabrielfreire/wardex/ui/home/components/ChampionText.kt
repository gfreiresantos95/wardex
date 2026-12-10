package com.gabrielfreire.wardex.ui.home.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.FailureReason

/** Os títulos vêm da API em minúscula ("a Espada Darkin"); na tela começam com maiúscula. */
fun String.capitalizedTitle(): String = replaceFirstChar { it.titlecase() }

/** Traduz a classe do campeão, que a API envia em inglês mesmo em pt_BR. Classes novas aparecem como vieram. */
@Composable
fun tagLabel(tag: String): String = when (tag) {
    "Assassin" -> stringResource(R.string.tag_assassin)
    "Fighter" -> stringResource(R.string.tag_fighter)
    "Mage" -> stringResource(R.string.tag_mage)
    "Marksman" -> stringResource(R.string.tag_marksman)
    "Support" -> stringResource(R.string.tag_support)
    "Tank" -> stringResource(R.string.tag_tank)
    else -> tag
}

/** Mensagem de tela cheia, usada quando não há nada salvo para mostrar. */
@StringRes
fun FailureReason.fullScreenMessage(): Int = when (this) {
    FailureReason.NO_CONNECTION -> R.string.error_no_connection
    FailureReason.SERVER -> R.string.error_server
    FailureReason.INVALID_DATA -> R.string.error_invalid_data
}

/** Mensagem curta, usada quando a atualização falha mas há dados salvos na tela. */
@StringRes
fun FailureReason.refreshMessage(): Int = when (this) {
    FailureReason.NO_CONNECTION -> R.string.error_refresh_no_connection
    FailureReason.SERVER, FailureReason.INVALID_DATA -> R.string.error_refresh_failed
}
