package com.gabrielfreire.wardex.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Item da loja salvo no cache. [position] é a ordem da loja calculada no download; sempre ordene por ela.
 * [stats] guarda uma linha de atributo por linha de texto.
 */
@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String,
    val position: Int,
    val name: String,
    val plaintext: String,
    val stats: String,
    val effects: String,
    /** Nome de [com.gabrielfreire.wardex.domain.model.ItemCategory]. */
    val category: String,
    val goldTotal: Int,
    val goldBase: Int,
    val goldSell: Int,
    val from: List<String>,
    val into: List<String>,
    val icon: String,
    val searchTerms: String,
)

/**
 * Versão do patch e idioma de cada conjunto de dados salvo além dos campeões (que usam o `cache_info`).
 * Uma linha por conjunto, identificado por [dataset] (ex.: [ITEMS]).
 */
@Entity(tableName = "dataset_info")
data class DatasetInfoEntity(
    @PrimaryKey val dataset: String,
    val version: String,
    val language: String,
) {
    companion object {
        const val ITEMS = "items"
    }
}
