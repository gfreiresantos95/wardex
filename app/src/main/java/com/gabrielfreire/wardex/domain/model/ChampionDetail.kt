package com.gabrielfreire.wardex.domain.model

/**
 * Detalhes de um campeão, exibidos na tela de detalhe.
 *
 * @property lore história completa.
 * @property resource recurso usado nas habilidades, já no idioma dos dados (ex.: "Mana", "Energia").
 * @property ratings notas de 0 a 10 dadas pela Riot.
 * @property abilities passiva seguida de Q, W, E e R.
 * @property skins skins com arte própria; a primeira é a padrão.
 * @property allyTips dicas para quem joga com o campeão.
 * @property enemyTips dicas para quem joga contra o campeão.
 */
data class ChampionDetail(
    val id: String,
    val name: String,
    val title: String,
    val lore: String,
    val tags: List<String>,
    val resource: String,
    val ratings: ChampionRatings,
    val abilities: List<Ability>,
    val skins: List<Skin>,
    val allyTips: List<String>,
    val enemyTips: List<String>,
    val splash: String,
)

data class ChampionRatings(
    val attack: Int,
    val defense: Int,
    val magic: Int,
    val difficulty: Int,
)

/**
 * Habilidade do campeão.
 *
 * @property slot posição da habilidade: passiva ou uma das teclas Q, W, E e R.
 * @property cooldown tempo de recarga por nível, em segundos (ex.: "7" ou "12/11/10"). Nulo na passiva.
 * @property cost custo por nível (ex.: "55/65/75"). Nulo quando a habilidade não tem custo.
 */
data class Ability(
    val slot: AbilitySlot,
    val name: String,
    val description: String,
    val icon: String,
    val cooldown: String? = null,
    val cost: String? = null,
)

enum class AbilitySlot { PASSIVE, Q, W, E, R }

/** Skin do campeão. [name] é nulo na skin padrão, que a API chama de "default". */
data class Skin(
    val num: Int,
    val name: String?,
    val splash: String,
    val loading: String,
)
