package com.gabrielfreire.wardex.data.remote

import java.util.Locale

/**
 * Idiomas do Data Dragon (lista em `cdn/languages.json`) e a escolha do mais próximo do idioma do aparelho.
 *
 * O idioma entra no caminho das URLs de dados (`cdn/{versão}/data/{idioma}/...`). Um código fora da
 * lista responde 403, então o app só pede códigos desta lista.
 */
object DataDragonLanguages {
    /** Usado quando o idioma do aparelho não tem tradução no Data Dragon. */
    const val FALLBACK = "en_US"

    val Supported: Set<String> = setOf(
        "ar_AE", "cs_CZ", "de_DE", "el_GR", "en_AU", "en_GB", "en_PH", "en_SG", "en_US", "es_AR",
        "es_ES", "es_MX", "fr_FR", "hu_HU", "id_ID", "it_IT", "ja_JP", "ko_KR", "pl_PL", "pt_BR",
        "ro_RO", "ru_RU", "th_TH", "tr_TR", "vi_VN", "zh_CN", "zh_MY", "zh_TW",
    )

    /** Variante preferida dos idiomas com mais de uma no Data Dragon. Declarada antes do uso. */
    private val PreferredVariant = mapOf("en" to "en_US", "es" to "es_ES", "zh" to "zh_CN")

    /** Variante padrão de cada idioma, para países sem variante própria (ex.: pt-PT → pt_BR, en-CA → en_US). */
    private val DefaultByLanguage: Map<String, String> = Supported
        .groupBy { it.substringBefore('_') }
        .mapValues { (language, codes) -> codes.singleOrNull() ?: PreferredVariant.getValue(language) }

    /** Espanhol da América Latina: países sem variante própria usam a do México. */
    private const val LATIN_AMERICAN_SPANISH = "es_MX"

    /** Chinês tradicional: escrita Hant ou regiões que a usam. */
    private const val TRADITIONAL_CHINESE = "zh_TW"
    private val TraditionalChineseRegions = setOf("TW", "HK", "MO")

    fun forLocale(locale: Locale): String {
        // O Android antigo devolve "in" (código obsoleto) para indonésio.
        val language = if (locale.language == "in") "id" else locale.language
        val country = locale.country
        val exact = "${language}_$country"
        return when {
            exact in Supported -> exact
            language == "zh" && (locale.script == "Hant" || country in TraditionalChineseRegions) -> TRADITIONAL_CHINESE
            language == "es" && country.isNotEmpty() -> LATIN_AMERICAN_SPANISH
            else -> DefaultByLanguage[language] ?: FALLBACK
        }
    }
}
