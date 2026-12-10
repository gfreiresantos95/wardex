package com.gabrielfreire.wardex.data.remote

import java.util.Locale
import javax.inject.Inject

/** Idioma em que os dados do Data Dragon devem ser pedidos. Injetado para poder ser trocado nos testes. */
fun interface DataLanguageProvider {
    /** Código do Data Dragon (ex.: "pt_BR"). */
    fun current(): String
}

/**
 * Segue o idioma do aparelho. O `Locale.getDefault()` é atualizado pelo sistema quando o usuário troca o
 * idioma, então cada chamada já devolve o idioma atual.
 */
class DeviceDataLanguageProvider @Inject constructor() : DataLanguageProvider {
    override fun current(): String = DataDragonLanguages.forLocale(Locale.getDefault())
}
