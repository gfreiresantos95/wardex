package com.gabrielfreire.wardex.data.repository

import com.gabrielfreire.wardex.data.local.ChampionDao
import com.gabrielfreire.wardex.data.local.ChampionDetailEntity
import com.gabrielfreire.wardex.data.local.WardexDatabase
import com.gabrielfreire.wardex.data.local.toEntity
import com.gabrielfreire.wardex.data.remote.ChampionRemoteDataSource
import com.gabrielfreire.wardex.data.remote.RemoteError
import com.gabrielfreire.wardex.di.NetworkModule
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.testutil.champion
import com.gabrielfreire.wardex.testutil.championDetailDto
import com.gabrielfreire.wardex.testutil.inMemoryDatabase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class DefaultChampionRepositoryTest {
    private val remote = mockk<ChampionRemoteDataSource>()
    private lateinit var database: WardexDatabase
    private lateinit var dao: ChampionDao
    private lateinit var repository: DefaultChampionRepository

    /** Idioma do aparelho visto pelo repository. */
    private var language = "pt_BR"

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        dao = database.championDao()
        repository = DefaultChampionRepository(remote, dao, NetworkModule.provideJson(), { language })
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `com cache vazio baixa os campeoes e salva na ordem da API`() = runTest {
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchChampions("16.24.1", "pt_BR") } returns listOf(champion("Zed"), champion("Aatrox"))

        val result = repository.refresh()

        assertEquals(RefreshResult.Updated, result)
        assertEquals(listOf("Zed", "Aatrox"), dao.getAll().map { it.id })
        assertEquals("16.24.1", dao.getCacheInfo()?.version)
    }

    @Test
    fun `duas atualizacoes ao mesmo tempo baixam os campeoes uma vez so`() = runTest {
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchChampions("16.24.1", "pt_BR") } coAnswers {
            delay(DOWNLOAD_DELAY_MILLIS)
            listOf(champion("Ahri"))
        }

        val first = async { repository.refresh() }
        val second = async { repository.refresh() }

        assertEquals(setOf(RefreshResult.Updated, RefreshResult.UpToDate), setOf(first.await(), second.await()))
        coVerify(exactly = 1) { remote.fetchChampions(any(), any()) }
    }

    @Test
    fun `a versao dos dados acompanha o cache`() = runTest {
        assertNull(repository.observeDataVersion().first())

        dao.replaceAll("16.24.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))

        assertEquals("16.24.1", repository.observeDataVersion().first())
    }

    @Test
    fun `com cache na versao atual nao baixa os campeoes de novo`() = runTest {
        dao.replaceAll("16.24.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"

        val result = repository.refresh()

        assertEquals(RefreshResult.UpToDate, result)
        coVerify(exactly = 0) { remote.fetchChampions(any(), any()) }
    }

    @Test
    fun `com patch novo substitui o cache`() = runTest {
        dao.replaceAll("16.23.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchChampions("16.24.1", "pt_BR") } returns listOf(champion("Zed"))

        val result = repository.refresh()

        assertEquals(RefreshResult.Updated, result)
        assertEquals(listOf("Zed"), dao.getAll().map { it.id })
        assertEquals("16.24.1", dao.getCacheInfo()?.version)
    }

    @Test
    fun `sem conexao mantem o cache e informa NO_CONNECTION`() = runTest {
        dao.replaceAll("16.23.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchLatestVersion() } throws RemoteError.Network(IOException("offline"))

        val result = repository.refresh()

        assertEquals(RefreshResult.Failed(FailureReason.NO_CONNECTION), result)
        assertEquals(listOf("Ahri"), dao.getAll().map { it.id })
    }

    @Test
    fun `erro HTTP vira SERVER e resposta invalida vira INVALID_DATA`() = runTest {
        coEvery { remote.fetchLatestVersion() } throws RemoteError.Http(503)
        assertEquals(RefreshResult.Failed(FailureReason.SERVER), repository.refresh())

        coEvery { remote.fetchLatestVersion() } throws RemoteError.InvalidResponse("quebrado")
        assertEquals(RefreshResult.Failed(FailureReason.INVALID_DATA), repository.refresh())
    }

    @Test
    fun `lista vazia da API nao apaga o cache`() = runTest {
        dao.replaceAll("16.23.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchChampions("16.24.1", "pt_BR") } returns emptyList()

        val result = repository.refresh()

        assertEquals(RefreshResult.Failed(FailureReason.INVALID_DATA), result)
        assertEquals(listOf("Ahri"), dao.getAll().map { it.id })
        assertEquals("16.23.1", dao.getCacheInfo()?.version)
    }

    @Test
    fun `detalhe nao salvo e baixado na versao da lista e salvo`() = runTest {
        dao.replaceAll("16.23.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchChampionDetail("16.23.1", "pt_BR", "Ahri") } returns championDetailDto("Ahri")

        val result = repository.refreshChampionDetail("Ahri")

        assertEquals(RefreshResult.Updated, result)
        val detail = repository.observeChampionDetail("Ahri").first()
        assertEquals("Ahri", detail?.name)
        assertEquals(
            "https://ddragon.leagueoflegends.com/cdn/16.23.1/img/spell/AhriQ.png",
            detail?.abilities?.get(1)?.icon
        )
        coVerify(exactly = 0) { remote.fetchLatestVersion() }
    }

    @Test
    fun `detalhe salvo na mesma versao nao e baixado de novo`() = runTest {
        dao.replaceAll("16.24.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchChampionDetail("16.24.1", "pt_BR", "Ahri") } returns championDetailDto("Ahri")
        repository.refreshChampionDetail("Ahri")

        val result = repository.refreshChampionDetail("Ahri")

        assertEquals(RefreshResult.UpToDate, result)
        coVerify(exactly = 1) { remote.fetchChampionDetail(any(), any(), any()) }
    }

    @Test
    fun `detalhe salvo ilegivel e baixado de novo`() = runTest {
        dao.replaceAll("16.24.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        dao.upsertDetail(ChampionDetailEntity(id = "Ahri", version = "16.24.1", payload = "{quebrado"))
        coEvery { remote.fetchChampionDetail("16.24.1", "pt_BR", "Ahri") } returns championDetailDto("Ahri")

        assertNull(repository.observeChampionDetail("Ahri").first())
        assertEquals(RefreshResult.Updated, repository.refreshChampionDetail("Ahri"))
        assertEquals("Ahri", repository.observeChampionDetail("Ahri").first()?.name)
    }

    @Test
    fun `patch novo apaga os detalhes salvos da versao anterior`() = runTest {
        dao.replaceAll("16.23.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchChampionDetail("16.23.1", "pt_BR", "Ahri") } returns championDetailDto("Ahri")
        repository.refreshChampionDetail("Ahri")
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchChampions("16.24.1", "pt_BR") } returns listOf(champion("Ahri"))

        repository.refresh()

        assertNull(repository.observeChampionDetail("Ahri").first())
    }

    @Test
    fun `falha ao baixar o detalhe vira Failed sem lancar excecao`() = runTest {
        dao.replaceAll("16.24.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchChampionDetail("16.24.1", "pt_BR", "Ahri") } throws
            RemoteError.Network(IOException("offline"))

        val result = repository.refreshChampionDetail("Ahri")

        assertEquals(RefreshResult.Failed(FailureReason.NO_CONNECTION), result)
        assertNull(repository.observeChampionDetail("Ahri").first())
    }

    @Test
    fun `troca de idioma baixa os campeoes de novo mesmo sem patch novo`() = runTest {
        dao.replaceAll("16.24.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchChampions("16.24.1", "en_US") } returns listOf(champion("Ahri"), champion("Zed"))
        language = "en_US"

        val result = repository.refresh()

        assertEquals(RefreshResult.Updated, result)
        assertEquals("en_US", dao.getCacheInfo()?.language)
        assertEquals(listOf("Ahri", "Zed"), dao.getAll().map { it.id })
    }

    @Test
    fun `detalhe e baixado no idioma da lista salva`() = runTest {
        dao.replaceAll("16.24.1", "es_MX", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchChampionDetail("16.24.1", "es_MX", "Ahri") } returns championDetailDto("Ahri")

        assertEquals(RefreshResult.Updated, repository.refreshChampionDetail("Ahri"))
    }

    @Test
    fun `troca de idioma apaga os detalhes salvos no idioma anterior`() = runTest {
        dao.replaceAll("16.24.1", "pt_BR", listOf(champion("Ahri").toEntity(0)))
        coEvery { remote.fetchChampionDetail("16.24.1", "pt_BR", "Ahri") } returns championDetailDto("Ahri")
        repository.refreshChampionDetail("Ahri")
        coEvery { remote.fetchLatestVersion() } returns "16.24.1"
        coEvery { remote.fetchChampions("16.24.1", "en_US") } returns listOf(champion("Ahri"))
        language = "en_US"

        repository.refresh()

        assertNull(repository.observeChampionDetail("Ahri").first())
    }

    private companion object {
        const val DOWNLOAD_DELAY_MILLIS = 100L
    }
}
