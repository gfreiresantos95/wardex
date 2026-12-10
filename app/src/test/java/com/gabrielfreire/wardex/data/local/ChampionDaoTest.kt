package com.gabrielfreire.wardex.data.local

import app.cash.turbine.test
import com.gabrielfreire.wardex.testutil.champion
import com.gabrielfreire.wardex.testutil.inMemoryDatabase
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ChampionDaoTest {
    private lateinit var database: WardexDatabase
    private lateinit var dao: ChampionDao

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        dao = database.championDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `cache vazio nao tem versao nem campeoes`() = runTest {
        assertNull(dao.getCacheInfo())
        assertEquals(0, dao.count())
    }

    @Test
    fun `getAll devolve os campeoes ordenados pela posicao da API`() = runTest {
        val entities = listOf(
            champion("Zed").toEntity(position = 0),
            champion("Aatrox").toEntity(position = 1),
            champion("MonkeyKing").toEntity(position = 2),
        )

        dao.replaceAll("16.24.1", "pt_BR", entities.reversed())

        assertEquals(listOf("Zed", "Aatrox", "MonkeyKing"), dao.getAll().map { it.id })
    }

    @Test
    fun `replaceAll troca todo o cache e a versao`() = runTest {
        dao.replaceAll("16.23.1", "pt_BR", listOf(champion("Ahri").toEntity(0), champion("Akali").toEntity(1)))

        dao.replaceAll("16.24.1", "pt_BR", listOf(champion("Zed").toEntity(0)))

        assertEquals(listOf("Zed"), dao.getAll().map { it.id })
        assertEquals("16.24.1", dao.getCacheInfo()?.version)
    }

    @Test
    fun `tags e urls sobrevivem ao ida e volta do banco`() = runTest {
        val original = champion("Aatrox", tags = listOf("Fighter", "Tank"))

        dao.replaceAll("16.24.1", "pt_BR", listOf(original.toEntity(0)))

        assertEquals(original, dao.getAll().single().toDomain())
    }

    @Test
    fun `observeCount emite a cada troca do cache`() = runTest {
        dao.observeCount().test {
            assertEquals(0, awaitItem())

            dao.replaceAll("16.24.1", "pt_BR", listOf(champion("Ahri").toEntity(0), champion("Zed").toEntity(1)))

            assertEquals(2, awaitItem())
        }
    }
}
