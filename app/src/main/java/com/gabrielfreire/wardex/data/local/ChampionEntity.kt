package com.gabrielfreire.wardex.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Campeão salvo no cache.
 *
 * @property position posição na resposta da API (a partir de 0). Define a ordem de exibição.
 */
@Entity(
    tableName = "champions",
    indices = [Index(value = ["position"], unique = true)],
)
data class ChampionEntity(
    @PrimaryKey val id: String,
    val position: Int,
    val key: String,
    val name: String,
    val title: String,
    val blurb: String,
    val tags: List<String>,
    val difficulty: Int,
    val iconUrl: String,
    val splashUrl: String,
    val loadingUrl: String,
)

/** Metadados do cache. Tem uma única linha (id = 0). */
@Entity(tableName = "cache_info")
data class CacheInfoEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    /** Versão do patch dos dados salvos. */
    val version: String,
    /**
     * Idioma dos dados salvos (código do Data Dragon). Até a versão 2 do banco era sempre pt_BR,
     * valor que a migração dá aos caches existentes.
     */
    @ColumnInfo(defaultValue = "pt_BR")
    val language: String,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}

/**
 * Detalhes de um campeão, guardados como vieram da API (JSON do `ChampionDetailDto`).
 * A conversão para o modelo de domínio acontece na leitura, no repository.
 *
 * @property version versão do patch em que os detalhes foram baixados.
 */
@Entity(tableName = "champion_details")
data class ChampionDetailEntity(
    @PrimaryKey val id: String,
    val version: String,
    val payload: String,
)
