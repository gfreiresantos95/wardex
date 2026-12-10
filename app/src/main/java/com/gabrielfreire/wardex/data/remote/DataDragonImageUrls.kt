package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.domain.model.ChampionImages

/**
 * Monta as URLs de imagem do Data Dragon.
 *
 * O ícone depende da versão do patch; splash e loading não. O sufixo `_0` é a skin padrão.
 */
object DataDragonImageUrls {
    private const val DEFAULT_SKIN = 0

    fun icon(version: String, imageFile: String): String =
        "${DataDragonConfig.BASE_URL}cdn/$version/img/champion/$imageFile"

    fun splash(championId: String): String =
        "${DataDragonConfig.BASE_URL}cdn/img/champion/splash/${championId}_$DEFAULT_SKIN.jpg"

    fun loading(championId: String): String =
        "${DataDragonConfig.BASE_URL}cdn/img/champion/loading/${championId}_$DEFAULT_SKIN.jpg"

    fun forChampion(version: String, championId: String, imageFile: String) = ChampionImages(
        icon = icon(version, imageFile),
        splash = splash(championId),
        loading = loading(championId),
    )
}
