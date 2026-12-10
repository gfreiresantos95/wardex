package com.gabrielfreire.wardex.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Banco local. Ao mudar uma entidade, suba a [version] e declare a migração. Os schemas de cada
 * versão ficam em `app/schemas/` e são usados pelas migrações automáticas e pelos testes.
 *
 * - 1 → 2: tabela `champion_details` (tela de detalhe).
 * - 2 → 3: coluna `language` em `cache_info` (idioma dos dados segue o do aparelho).
 * - 3 → 4: tabelas `items` e `dataset_info` (catálogo de itens).
 */
@Database(
    entities = [
        ChampionEntity::class,
        CacheInfoEntity::class,
        ChampionDetailEntity::class,
        ItemEntity::class,
        DatasetInfoEntity::class,
    ],
    version = 4,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
    ],
)
@TypeConverters(Converters::class)
abstract class WardexDatabase : RoomDatabase() {
    abstract fun championDao(): ChampionDao

    abstract fun itemDao(): ItemDao

    companion object {
        const val NAME = "wardex.db"
    }
}
