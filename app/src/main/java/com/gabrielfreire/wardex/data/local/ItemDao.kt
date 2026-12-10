package com.gabrielfreire.wardex.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY position")
    fun observeAll(): Flow<List<ItemEntity>>

    @Query("SELECT COUNT(*) FROM items")
    suspend fun count(): Int

    @Query("SELECT * FROM dataset_info WHERE dataset = :dataset")
    suspend fun getDatasetInfo(dataset: String): DatasetInfoEntity?

    /**
     * Troca todos os itens pelos da [version] e do [language] de uma vez: quem observa nunca vê a troca pela
     * metade.
     */
    @Transaction
    suspend fun replaceAll(version: String, language: String, items: List<ItemEntity>) {
        deleteAll()
        insertAll(items)
        upsertDatasetInfo(DatasetInfoEntity(DatasetInfoEntity.ITEMS, version, language))
    }

    @Query("DELETE FROM items")
    suspend fun deleteAll()

    @Insert
    suspend fun insertAll(items: List<ItemEntity>)

    @Upsert
    suspend fun upsertDatasetInfo(info: DatasetInfoEntity)
}
