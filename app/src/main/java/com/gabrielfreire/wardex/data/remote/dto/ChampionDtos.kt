package com.gabrielfreire.wardex.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Resposta de `champion.json`. O campo [data] é um objeto JSON indexado pelo id do campeão.
 * A ordem das chaves é a ordem da API, preservada pelo [Map] (LinkedHashMap) do kotlinx.serialization.
 */
@Serializable
data class ChampionListResponseDto(
    val version: String,
    val data: Map<String, ChampionDto>,
)

@Serializable
data class ChampionDto(
    val id: String,
    val key: String,
    val name: String,
    val title: String,
    val blurb: String = "",
    val tags: List<String> = emptyList(),
    val info: ChampionInfoDto = ChampionInfoDto(),
    val image: ChampionImageDto,
)

@Serializable
data class ChampionInfoDto(
    val difficulty: Int = 0,
)

@Serializable
data class ChampionImageDto(
    /** Nome do arquivo do ícone (ex.: "Aatrox.png"). */
    val full: String,
)
