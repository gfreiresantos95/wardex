package com.gabrielfreire.wardex.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class DataDragonLanguagesTest {
    private fun languageFor(tag: String) = DataDragonLanguages.forLocale(Locale.forLanguageTag(tag))

    @Test
    fun `idioma e pais com traducao propria usam o codigo exato`() {
        assertEquals("pt_BR", languageFor("pt-BR"))
        assertEquals("en_GB", languageFor("en-GB"))
        assertEquals("es_AR", languageFor("es-AR"))
        assertEquals("ja_JP", languageFor("ja-JP"))
    }

    @Test
    fun `pais sem traducao propria usa a variante padrao do idioma`() {
        assertEquals("pt_BR", languageFor("pt-PT"))
        assertEquals("en_US", languageFor("en-CA"))
        assertEquals("fr_FR", languageFor("fr-CA"))
        assertEquals("de_DE", languageFor("de-AT"))
        assertEquals("ko_KR", languageFor("ko"))
    }

    @Test
    fun `espanhol fora da Espanha usa o da America Latina`() {
        assertEquals("es_ES", languageFor("es-ES"))
        assertEquals("es_ES", languageFor("es"))
        assertEquals("es_MX", languageFor("es-CO"))
        assertEquals("es_MX", languageFor("es-419"))
    }

    @Test
    fun `chines tradicional e simplificado`() {
        assertEquals("zh_TW", languageFor("zh-TW"))
        assertEquals("zh_TW", languageFor("zh-Hant-HK"))
        assertEquals("zh_TW", languageFor("zh-Hant"))
        assertEquals("zh_CN", languageFor("zh-CN"))
        assertEquals("zh_CN", languageFor("zh-Hans-SG"))
        assertEquals("zh_MY", languageFor("zh-MY"))
    }

    @Test
    fun `indonesio com o codigo antigo do Android`() {
        @Suppress("DEPRECATION") // Construtor usado de propósito: é ele que gera o código antigo "in".
        val legacy = Locale("in", "ID")

        assertEquals("id_ID", DataDragonLanguages.forLocale(legacy))
        assertEquals("id_ID", languageFor("id-ID"))
    }

    @Test
    fun `idioma sem traducao usa ingles`() {
        assertEquals("en_US", languageFor("nl-NL"))
        assertEquals("en_US", languageFor("sv"))
    }

    @Test
    fun `todo resultado esta na lista do Data Dragon`() {
        Locale.getAvailableLocales().forEach { locale ->
            val language = DataDragonLanguages.forLocale(locale)
            assertTrue("$locale → $language", language in DataDragonLanguages.Supported)
        }
    }
}
