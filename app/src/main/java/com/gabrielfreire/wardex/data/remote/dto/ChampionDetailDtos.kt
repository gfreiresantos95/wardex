package com.gabrielfreire.wardex.data.remote.dto

import kotlinx.serialization.Serializable

/** Resposta de `champion/{id}.json`. O campo [data] tem uma única chave: o id do campeão. */
@Serializable
data class ChampionDetailResponseDto(
    val version: String,
    val data: Map<String, ChampionDetailDto>,
)

@Serializable
data class ChampionDetailDto(
    val id: String,
    val name: String,
    val title: String,
    val lore: String = "",
    val tags: List<String> = emptyList(),
    val partype: String = "",
    val info: ChampionDetailInfoDto = ChampionDetailInfoDto(),
    val allytips: List<String> = emptyList(),
    val enemytips: List<String> = emptyList(),
    val skins: List<SkinDto> = emptyList(),
    val spells: List<SpellDto> = emptyList(),
    val passive: PassiveDto,
)

@Serializable
data class ChampionDetailInfoDto(
    val attack: Int = 0,
    val defense: Int = 0,
    val magic: Int = 0,
    val difficulty: Int = 0,
)

@Serializable
data class SkinDto(
    val num: Int,
    val name: String,
    /** Presente nas variações (cromas e formas) de outra skin, que não têm arte própria. */
    val parentSkin: Int? = null,
)

@Serializable
data class SpellDto(
    val name: String,
    val description: String = "",
    val cooldownBurn: String = "",
    val costBurn: String = "",
    val image: ChampionImageDto,
)

@Serializable
data class PassiveDto(
    val name: String,
    val description: String = "",
    val image: ChampionImageDto,
)
