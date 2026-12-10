package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.domain.model.ChampionImages

/**
 * Monta as URLs de imagem do Data Dragon.
 *
 * Ícones de campeão, habilidade, passiva e item dependem da versão do patch; as artes (splash e loading) não.
 * O sufixo `_N` das artes é o número da skin, e `_0` é a skin padrão.
 */
object DataDragonImageUrls {
    const val DEFAULT_SKIN = 0

    fun icon(version: String, imageFile: String): String =
        "${DataDragonConfig.BASE_URL}cdn/$version/img/champion/$imageFile"

    fun splash(championId: String, skin: Int = DEFAULT_SKIN): String =
        "${DataDragonConfig.BASE_URL}cdn/img/champion/splash/${championId}_$skin.jpg"

    fun loading(championId: String, skin: Int = DEFAULT_SKIN): String =
        "${DataDragonConfig.BASE_URL}cdn/img/champion/loading/${championId}_$skin.jpg"

    fun spell(version: String, imageFile: String): String =
        "${DataDragonConfig.BASE_URL}cdn/$version/img/spell/$imageFile"

    fun passive(version: String, imageFile: String): String =
        "${DataDragonConfig.BASE_URL}cdn/$version/img/passive/$imageFile"

    fun item(version: String, imageFile: String): String =
        "${DataDragonConfig.BASE_URL}cdn/$version/img/item/$imageFile"

    fun forChampion(version: String, championId: String, imageFile: String) = ChampionImages(
        icon = icon(version, imageFile),
        splash = splash(championId),
        loading = loading(championId),
    )
}
