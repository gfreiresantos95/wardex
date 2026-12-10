package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.di.NetworkModule
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class ChampionRemoteDataSourceTest {
    private val server = MockWebServer()
    private val dispatcher = StandardTestDispatcher()
    private lateinit var dataSource: ChampionRemoteDataSource

    @Before
    fun setUp() {
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(NetworkModule.provideJson().asConverterFactory("application/json".toMediaType()))
            .build()
            .create(DataDragonApi::class.java)
        dataSource = ChampionRemoteDataSource(api, dispatcher)
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `fetchLatestVersion retorna a primeira versao da lista`() = runTest(dispatcher) {
        server.enqueue(jsonResponse("""["16.24.1","16.23.1","16.22.1"]"""))

        assertEquals("16.24.1", dataSource.fetchLatestVersion())
        assertEquals("/api/versions.json", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `fetchLatestVersion com lista vazia lanca InvalidResponse`() = runTest(dispatcher) {
        server.enqueue(jsonResponse("[]"))

        assertThrows<RemoteError.InvalidResponse> { dataSource.fetchLatestVersion() }
    }

    @Test
    fun `fetchChampions pede o idioma pt_BR da versao informada`() = runTest(dispatcher) {
        server.enqueue(jsonResponse(fixture("champion.json")))

        dataSource.fetchChampions("16.24.1")

        assertEquals("/cdn/16.24.1/data/pt_BR/champion.json", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `fetchChampions preserva a ordem da API e mapeia os campos`() = runTest(dispatcher) {
        server.enqueue(jsonResponse(fixture("champion.json")))

        val champions = dataSource.fetchChampions("16.24.1")

        assertEquals(listOf("Zed", "Aatrox", "MonkeyKing"), champions.map { it.id })
        val wukong = champions.last()
        assertEquals("62", wukong.key)
        assertEquals("Wukong", wukong.name)
        assertEquals("o Rei Macaco", wukong.title)
        assertEquals(listOf("Fighter", "Tank"), wukong.tags)
        assertEquals(3, wukong.difficulty)
        assertEquals(
            "https://ddragon.leagueoflegends.com/cdn/16.24.1/img/champion/MonkeyKing.png",
            wukong.images.icon,
        )
        assertEquals(
            "https://ddragon.leagueoflegends.com/cdn/img/champion/splash/MonkeyKing_0.jpg",
            wukong.images.splash,
        )
    }

    @Test
    fun `erro HTTP vira RemoteError Http com o codigo`() = runTest(dispatcher) {
        server.enqueue(MockResponse.Builder().code(503).build())

        val error = assertThrows<RemoteError.Http> { dataSource.fetchChampions("16.24.1") }
        assertEquals(503, error.code)
    }

    @Test
    fun `JSON invalido vira RemoteError InvalidResponse`() = runTest(dispatcher) {
        server.enqueue(jsonResponse("""{"version":"16.24.1","data":{"Zed":{"id":"Zed"}}}"""))

        assertThrows<RemoteError.InvalidResponse> { dataSource.fetchChampions("16.24.1") }
    }

    @Test
    fun `falha de conexao vira RemoteError Network`() = runTest(dispatcher) {
        server.enqueue(MockResponse.Builder().onRequestStart(SocketEffect.CloseSocket()).build())

        assertThrows<RemoteError.Network> { dataSource.fetchLatestVersion() }
    }

    private fun jsonResponse(body: String) = MockResponse.Builder()
        .code(200)
        .addHeader("Content-Type", "application/json")
        .body(body)
        .build()

    private fun fixture(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource(name)) { "Fixture $name não encontrada" }.readText()

    private suspend inline fun <reified T : Throwable> assertThrows(block: suspend () -> Unit): T {
        try {
            block()
        } catch (e: Throwable) {
            assertTrue("Esperado ${T::class.simpleName}, mas foi ${e::class.simpleName}", e is T)
            return e as T
        }
        fail("Esperado ${T::class.simpleName}, mas nenhuma exceção foi lançada")
        error("inalcançável")
    }
}
