package com.gabrielfreire.wardex.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Confere que as migrações preservam o cache de quem já tinha o app instalado.
 *
 * O banco antigo é criado com o SQL do schema exportado (`app/schemas/`, caminho passado pelo Gradle na
 * propriedade `room.schemaDir`), e o Room o abre na versão atual: ele roda as migrações e falha ao abrir
 * se o resultado não bater com as entidades. O `MigrationTestHelper` não é usado porque lê os schemas
 * dos assets, que o Robolectric não carrega nos testes unitários.
 */
@RunWith(RobolectricTestRunner::class)
class WardexDatabaseMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val databaseFile: File = context.getDatabasePath(TEST_DB)
    private var database: WardexDatabase? = null

    @Before
    fun setUp() {
        databaseFile.parentFile?.mkdirs()
        databaseFile.delete()
    }

    @After
    fun tearDown() {
        database?.close()
        context.deleteDatabase(TEST_DB)
    }

    @Test
    fun migracaoDa1_mantemOsCampeoesECriaATabelaDeDetalhes() = runTest {
        createDatabase(version = 1) {
            execSQL(
                "INSERT INTO champions (id, position, `key`, name, title, blurb, tags, difficulty, iconUrl, " +
                    "splashUrl, loadingUrl) VALUES ('Ahri', 0, '103', 'Ahri', 't', 'b', 'Mage', 5, 'i', 's', 'l')",
            )
            execSQL("INSERT INTO cache_info (id, version) VALUES (0, '16.24.1')")
        }

        val dao = openCurrentDatabase().championDao()

        assertEquals(listOf("Ahri"), dao.getAll().map { it.id })
        assertEquals("16.24.1", dao.getCacheInfo()?.version)
        assertNull(dao.getDetail("Ahri"))
    }

    @Test
    fun migracaoDa2_marcaOCacheExistenteComoPortugues() = runTest {
        createDatabase(version = 2) {
            execSQL("INSERT INTO cache_info (id, version) VALUES (0, '16.24.1')")
            execSQL("INSERT INTO champion_details (id, version, payload) VALUES ('Ahri', '16.24.1', '{}')")
        }

        val dao = openCurrentDatabase().championDao()

        // Até a versão 2 os dados eram sempre pt_BR, então o cache continua válido para aparelhos em português.
        assertEquals("pt_BR", dao.getCacheInfo()?.language)
        assertEquals("{}", dao.getDetail("Ahri")?.payload)
    }

    @Test
    fun migracaoDa3_mantemOsCampeoesECriaAsTabelasDeItens() = runTest {
        createDatabase(version = 3) {
            execSQL("INSERT INTO cache_info (id, version, language) VALUES (0, '16.24.1', 'en_US')")
        }

        val database = openCurrentDatabase()

        assertEquals("en_US", database.championDao().getCacheInfo()?.language)
        assertEquals(0, database.itemDao().count())
        assertNull(database.itemDao().getDatasetInfo(DatasetInfoEntity.ITEMS))
    }

    /** Cria o banco na [version] com o SQL do schema exportado, como o app daquela versão faria. */
    private fun createDatabase(version: Int, populate: SQLiteDatabase.() -> Unit) {
        val schema = readSchema(version)
        SQLiteDatabase.openOrCreateDatabase(databaseFile, null).use { db ->
            schema["entities"]!!.jsonArray.map { it.jsonObject }.forEach { entity ->
                val table = entity.text("tableName")
                db.execSQL(entity.text("createSql").replace(TABLE_NAME, table))
                entity["indices"]?.jsonArray?.forEach { index ->
                    db.execSQL(index.jsonObject.text("createSql").replace(TABLE_NAME, table))
                }
            }
            // Tabela de controle do Room, com o hash que identifica o schema dessa versão.
            schema["setupQueries"]!!.jsonArray.forEach { db.execSQL(it.jsonPrimitive.content) }
            db.version = version
            db.populate()
        }
    }

    private fun openCurrentDatabase(): WardexDatabase =
        Room.databaseBuilder(context, WardexDatabase::class.java, databaseFile.path)
            .allowMainThreadQueries()
            .build()
            .also { database = it }

    private fun readSchema(version: Int): JsonObject {
        val schemaDir = File(checkNotNull(System.getProperty("room.schemaDir")) { "room.schemaDir não definida" })
        val file = schemaDir.resolve("${WardexDatabase::class.java.name}/$version.json")
        return Json.parseToJsonElement(file.readText()).jsonObject["database"]!!.jsonObject
    }

    private fun JsonObject.text(key: String): String = this[key]!!.jsonPrimitive.content

    private companion object {
        const val TEST_DB = "migration-test.db"
        const val TABLE_NAME = "\${TABLE_NAME}"
    }
}
