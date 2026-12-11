package com.gabrielfreire.wardex.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ChampionDao {
    @Query("SELECT * FROM champions ORDER BY position")
    suspend fun getAll(): List<ChampionEntity>

    @Query("SELECT * FROM champions ORDER BY position")
    fun observeAll(): Flow<List<ChampionEntity>>

    /** Os primeiros [limit] campeões, na ordem da API. */
    @Query("SELECT * FROM champions ORDER BY position LIMIT :limit")
    fun observeFirst(limit: Int): Flow<List<ChampionEntity>>

    /**
     * Campeões a partir de [startPosition], paginados. As posições são contíguas (0..n-1),
     * então filtrar por posição equivale a pular os [startPosition] primeiros.
     */
    @Query("SELECT * FROM champions WHERE position >= :startPosition ORDER BY position")
    fun pagingSource(startPosition: Int): PagingSource<Int, ChampionEntity>

    @Query("SELECT COUNT(*) FROM champions")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM champions")
    suspend fun count(): Int

    @Query("SELECT * FROM cache_info WHERE id = ${CacheInfoEntity.SINGLE_ROW_ID}")
    suspend fun getCacheInfo(): CacheInfoEntity?

    @Query("SELECT * FROM cache_info WHERE id = ${CacheInfoEntity.SINGLE_ROW_ID}")
    fun observeCacheInfo(): Flow<CacheInfoEntity?>

    /**
     * Troca todo o cache pelos [champions] da [version] e do [language] de uma vez: quem observa nunca vê o
     * cache pela metade.
     * Os detalhes salvos são de outra versão ou idioma e também saem; são baixados de novo quando abertos.
     */
    @Transaction
    suspend fun replaceAll(version: String, language: String, champions: List<ChampionEntity>) {
        deleteAll()
        deleteAllDetails()
        insertAll(champions)
        upsertCacheInfo(CacheInfoEntity(version = version, language = language))
    }

    @Query("SELECT * FROM champion_details WHERE id = :id")
    fun observeDetail(id: String): Flow<ChampionDetailEntity?>

    @Query("SELECT * FROM champion_details WHERE id = :id")
    suspend fun getDetail(id: String): ChampionDetailEntity?

    @Upsert
    suspend fun upsertDetail(detail: ChampionDetailEntity)

    @Query("DELETE FROM champions")
    suspend fun deleteAll()

    @Query("DELETE FROM champion_details")
    suspend fun deleteAllDetails()

    @Insert
    suspend fun insertAll(champions: List<ChampionEntity>)

    @Upsert
    suspend fun upsertCacheInfo(info: CacheInfoEntity)
}
