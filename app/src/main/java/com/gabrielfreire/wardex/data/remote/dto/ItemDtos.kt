package com.gabrielfreire.wardex.data.remote.dto

import kotlinx.serialization.Serializable

/** Resposta de `item.json`. O campo [data] é um objeto JSON indexado pelo id do item. */
@Serializable
data class ItemListResponseDto(
    val data: Map<String, ItemDto>,
)

@Serializable
data class ItemDto(
    val name: String,
    /** Descrição com marcação do jogo (`<stats>`, `<passive>`, `<br>`). */
    val description: String = "",
    /** Apelidos para busca, separados por `;`. */
    val colloq: String = "",
    val plaintext: String = "",
    val from: List<String> = emptyList(),
    val into: List<String> = emptyList(),
    val image: ItemImageDto,
    val gold: ItemGoldDto,
    val tags: List<String> = emptyList(),
    /** Mapas em que o item existe, pelo id do mapa ("11" é o Summoner's Rift). */
    val maps: Map<String, Boolean> = emptyMap(),
    val inStore: Boolean = true,
    val hideFromAll: Boolean = false,
    val requiredChampion: String? = null,
    val requiredAlly: String? = null,
)

@Serializable
data class ItemImageDto(
    /** Nome do arquivo do ícone (ex.: "3031.png"). */
    val full: String,
)

@Serializable
data class ItemGoldDto(
    val base: Int = 0,
    val total: Int = 0,
    val sell: Int = 0,
    val purchasable: Boolean = false,
)
