package com.gabrielfreire.wardex.data.repository

import com.gabrielfreire.wardex.data.local.ItemDao
import com.gabrielfreire.wardex.data.local.WardexDatabase
import com.gabrielfreire.wardex.data.local.toEntity
import com.gabrielfreire.wardex.data.remote.ChampionRemoteDataSource
import com.gabrielfreire.wardex.data.remote.RemoteError
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.testutil.inMemoryDatabase
import com.gabrielfreire.wardex.testutil.item
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class DefaultItemRepositoryTest {
    private val remote = mockk<ChampionRemoteDataSource>()
    private lateinit var database: WardexDatabase
    private lateinit var dao: ItemDao
    private lateinit var repository: DefaultItemRepository

    /** Idioma do aparelho visto pelo repository. */
    private var language = "pt_BR"

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        dao = database.itemDao()
        repository = DefaultItemRepository(remote, dao) { language }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `com cache vazio baixa os itens e salva na ordem recebida`() = runTest {
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchItems("16.24.1", "pt_BR") } returns listOf(item("1055"), item("3031"))

        val result = repository.refresh()

        assertEquals(RefreshResult.Updated, result)
        assertEquals(listOf("1055", "3031"), repository.observeItems().first().map { it.id })
    }

    @Test
    fun `com cache na versao e no idioma atuais nao baixa de novo`() = runTest {
        dao.replaceAll("16.24.1", "pt_BR", listOf(item("3031").toEntity(0)))
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"

        val result = repository.refresh()

        assertEquals(RefreshResult.UpToDate, result)
        coVerify(exactly = 0) { remote.fetchItems(any(), any()) }
    }

    @Test
    fun `com patch novo ou idioma novo substitui o cache`() = runTest {
        dao.replaceAll("16.24.1", "pt_BR", listOf(item("3031").toEntity(0)))
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchItems("16.24.1", "en_US") } returns listOf(item("1001"))
        language = "en_US"

        val result = repository.refresh()

        assertEquals(RefreshResult.Updated, result)
        assertEquals(listOf("1001"), repository.observeItems().first().map { it.id })
    }

    @Test
    fun `falha de rede devolve o motivo e mantem o cache`() = runTest {
        dao.replaceAll("16.23.1", "pt_BR", listOf(item("3031").toEntity(0)))
        coEvery { remote.fetchLatestVersion() } throws RemoteError.Network(IOException("offline"))

        val result = repository.refresh()

        assertEquals(RefreshResult.Failed(FailureReason.NO_CONNECTION), result)
        assertEquals(listOf("3031"), repository.observeItems().first().map { it.id })
    }

    @Test
    fun `lista vazia nao substitui o cache`() = runTest {
        dao.replaceAll("16.23.1", "pt_BR", listOf(item("3031").toEntity(0)))
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchItems(any(), any()) } returns emptyList()

        val result = repository.refresh()

        assertEquals(RefreshResult.Failed(FailureReason.INVALID_DATA), result)
        assertEquals(listOf("3031"), repository.observeItems().first().map { it.id })
    }

    @Test
    fun `atributos e receita voltam do banco como foram salvos`() = runTest {
        val infinityEdge = item("3031", from = listOf("1038", "1037"))
            .copy(stats = listOf("65 de Dano de Ataque", "25% de Chance de Acerto Crítico"))
        dao.replaceAll("16.24.1", "pt_BR", listOf(infinityEdge.toEntity(0)))

        assertEquals(listOf(infinityEdge), repository.observeItems().first())
    }
}
