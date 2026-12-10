package com.gabrielfreire.wardex.domain.model

/**
 * Campeão de League of Legends, independente da fonte de dados.
 *
 * @property id identificador textual usado nas URLs do Data Dragon (ex.: "MonkeyKing").
 * @property key identificador numérico do jogo (ex.: "62").
 * @property name nome exibido (ex.: "Wukong").
 * @property title título do campeão (ex.: "o Rei Macaco").
 * @property blurb resumo da história.
 * @property tags classes do campeão (ex.: Fighter, Mage).
 * @property difficulty dificuldade de 0 a 10.
 */
data class Champion(
    val id: String,
    val key: String,
    val name: String,
    val title: String,
    val blurb: String,
    val tags: List<String>,
    val difficulty: Int,
    val images: ChampionImages,
)

/** URLs das imagens do campeão. */
data class ChampionImages(
    /** Ícone quadrado (120x120). */
    val icon: String,
    /** Arte horizontal completa (1215x717). */
    val splash: String,
    /** Arte vertical da tela de carregamento (308x560). */
    val loading: String,
)
