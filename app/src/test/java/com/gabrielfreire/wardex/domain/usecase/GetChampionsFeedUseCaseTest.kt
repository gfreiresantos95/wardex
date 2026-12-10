package com.gabrielfreire.wardex.domain.usecase

import androidx.paging.testing.asSnapshot
import app.cash.turbine.test
import com.gabrielfreire.wardex.data.local.ChampionDao
import com.gabrielfreire.wardex.data.local.WardexDatabase
import com.gabrielfreire.wardex.data.local.toEntity
import com.gabrielfreire.wardex.data.remote.ChampionRemoteDataSource
import com.gabrielfreire.wardex.data.repository.DefaultChampionRepository
import com.gabrielfreire.wardex.di.NetworkModule
import com.gabrielfreire.wardex.testutil.champion
import com.gabrielfreire.wardex.testutil.inMemoryDatabase
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Testa o caso de uso sobre o repository e o Room reais (só a rede é simulada). */
@RunWith(RobolectricTestRunner::class)
class GetChampionsFeedUseCaseTest {
    private lateinit var database: WardexDatabase
    private lateinit var dao: ChampionDao
    private lateinit var getChampionsFeed: GetChampionsFeedUseCase

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        dao = database.championDao()
        val repository = DefaultChampionRepository(
            mockk<ChampionRemoteDataSource>(),
            dao,
            NetworkModule.provideJson()
        ) { "pt_BR" }
        getChampionsFeed = GetChampionsFeedUseCase(repository)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private suspend fun saveChampions(count: Int): List<String> {
        val ids = (0 until count).map { "Champion%03d".format(it) }
        dao.replaceAll("16.24.1", "pt_BR", ids.mapIndexed { index, id -> champion(id).toEntity(index) })
        return ids
    }

    @Test
    fun `carrossel mostra os 5 primeiros na ordem da API`() = runTest {
        val ids = saveChampions(50)

        val carousel = getChampionsFeed().carousel.first()

        assertEquals(ids.take(5), carousel.map { it.id })
    }

    @Test
    fun `lista comeca no 6o campeao e nao repete nenhum do carrossel`() = runTest {
        val ids = saveChampions(50)
        val feed = getChampionsFeed()

        val carousel = feed.carousel.first().map { it.id }
        val list = feed.list.asSnapshot { scrollTo(index = 44) }.map { it.id }

        assertEquals(ids.drop(5), list)
        assertTrue(
            "Campeões repetidos: ${carousel intersect list.toSet()}",
            (carousel intersect list.toSet()).isEmpty()
        )
        assertEquals("Carrossel + lista devem cobrir todos os campeões", ids, carousel + list)
    }

    @Test
    fun `lista carrega por paginas conforme o scroll`() = runTest {
        saveChampions(173)

        val firstLoad = getChampionsFeed().list.asSnapshot()

        // Paging 3 carrega 3 páginas no primeiro load (initialLoadSize = 3 * pageSize).
        assertEquals(3 * GetChampionsFeedUseCase.PAGE_SIZE, firstLoad.size)
        assertEquals("Champion005", firstLoad.first().id)
    }

    @Test
    fun `com 5 campeoes ou menos a lista fica vazia`() = runTest {
        val ids = saveChampions(3)
        val feed = getChampionsFeed()

        assertEquals(ids, feed.carousel.first().map { it.id })
        assertTrue(feed.list.asSnapshot().isEmpty())
    }

    @Test
    fun `carrossel emite de novo quando o cache e atualizado`() = runTest {
        saveChampions(10)

        getChampionsFeed().carousel.test {
            assertEquals("Champion000", awaitItem().first().id)

            dao.replaceAll("16.25.1", "pt_BR", listOf(champion("Zed").toEntity(0)))

            assertEquals(listOf("Zed"), awaitItem().map { it.id })
        }
    }
}
