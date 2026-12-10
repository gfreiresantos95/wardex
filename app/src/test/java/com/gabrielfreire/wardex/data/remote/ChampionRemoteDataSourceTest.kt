package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.di.NetworkModule
import com.gabrielfreire.wardex.domain.model.AbilitySlot
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    fun `fetchItems pede o item json da versao e do idioma e devolve o catalogo`() = runTest(dispatcher) {
        server.enqueue(jsonResponse(fixture("item.json")))

        val items = dataSource.fetchItems("16.24.1", "en_US")

        assertEquals("/cdn/16.24.1/data/en_US/item.json", server.takeRequest().url.encodedPath)
        assertEquals(11, items.size)
    }

    @Test
    fun `fetchChampions pede o idioma pt_BR da versao informada`() = runTest(dispatcher) {
        server.enqueue(jsonResponse(fixture("champion.json")))

        dataSource.fetchChampions("16.24.1", "pt_BR")

        assertEquals("/cdn/16.24.1/data/pt_BR/champion.json", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `fetchChampions e fetchChampionDetail pedem o idioma informado`() = runTest(dispatcher) {
        server.enqueue(jsonResponse(fixture("champion.json")))
        server.enqueue(jsonResponse(fixture("champion_detail.json")))

        dataSource.fetchChampions("16.24.1", "en_US")
        dataSource.fetchChampionDetail("16.24.1", "zh_TW", "Ahri")

        assertEquals("/cdn/16.24.1/data/en_US/champion.json", server.takeRequest().url.encodedPath)
        assertEquals("/cdn/16.24.1/data/zh_TW/champion/Ahri.json", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `fetchChampions preserva a ordem da API e mapeia os campos`() = runTest(dispatcher) {
        server.enqueue(jsonResponse(fixture("champion.json")))

        val champions = dataSource.fetchChampions("16.24.1", "pt_BR")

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

        val error = assertThrows<RemoteError.Http> { dataSource.fetchChampions("16.24.1", "pt_BR") }
        assertEquals(503, error.code)
    }

    @Test
    fun `JSON invalido vira RemoteError InvalidResponse`() = runTest(dispatcher) {
        server.enqueue(jsonResponse("""{"version":"16.24.1","data":{"Zed":{"id":"Zed"}}}"""))

        assertThrows<RemoteError.InvalidResponse> { dataSource.fetchChampions("16.24.1", "pt_BR") }
    }

    @Test
    fun `falha de conexao vira RemoteError Network`() = runTest(dispatcher) {
        server.enqueue(MockResponse.Builder().onRequestStart(SocketEffect.CloseSocket()).build())

        assertThrows<RemoteError.Network> { dataSource.fetchLatestVersion() }
    }

    @Test
    fun `fetchChampionDetail pede o campeao no idioma e versao informados`() = runTest(dispatcher) {
        server.enqueue(jsonResponse(fixture("champion_detail.json")))

        dataSource.fetchChampionDetail("16.24.1", "pt_BR", "Ahri")

        assertEquals("/cdn/16.24.1/data/pt_BR/champion/Ahri.json", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `detalhe mapeia habilidades skins e textos sem marcacao`() = runTest(dispatcher) {
        server.enqueue(jsonResponse(fixture("champion_detail.json")))

        val detail = dataSource.fetchChampionDetail("16.24.1", "pt_BR", "Ahri").toDomain("16.24.1")

        assertEquals("a Raposa de Nove Caudas", detail.title)
        assertEquals(
            listOf(AbilitySlot.PASSIVE, AbilitySlot.Q, AbilitySlot.W, AbilitySlot.E, AbilitySlot.R),
            detail.abilities.map { it.slot },
        )
        val passive = detail.abilities.first()
        assertEquals(
            "Depois de abater 9 tropas ou monstros, Ahri se cura.\nDepois de eliminar um Campeão inimigo, " +
                "Ahri se cura em uma quantidade ainda maior.",
            passive.description,
        )
        assertNull(passive.cooldown)
        assertEquals("https://ddragon.leagueoflegends.com/cdn/16.24.1/img/passive/Ahri_SoulEater2.png", passive.icon)
        val q = detail.abilities[1]
        assertEquals("Orbe da Ilusão", q.name)
        assertEquals("7", q.cooldown)
        assertEquals("55/65/75/85/95", q.cost)
        assertEquals("https://ddragon.leagueoflegends.com/cdn/16.24.1/img/spell/AhriQ.png", q.icon)
        // A variação "(Ametista)" tem parentSkin e não tem arte própria, então fica de fora.
        assertEquals(listOf(0, 1, 2), detail.skins.map { it.num })
        assertNull(detail.skins.first().name)
        assertEquals("https://ddragon.leagueoflegends.com/cdn/img/champion/loading/Ahri_1.jpg", detail.skins[1].loading)
        assertEquals("Mana", detail.resource)
        assertEquals(2, detail.enemyTips.size)
    }

    @Test
    fun `detalhe sem o campeao pedido vira InvalidResponse`() = runTest(dispatcher) {
        server.enqueue(jsonResponse(fixture("champion_detail.json")))

        assertThrows<RemoteError.InvalidResponse> { dataSource.fetchChampionDetail("16.24.1", "pt_BR", "Zed") }
    }

    @Test
    fun `toPlainText troca br por quebra de linha e remove as outras marcacoes`() {
        val text = "Causa <magicDamage>80 de Dano Mágico</magicDamage>.<br><br><br>Depois <i>cura</i>.<br />Fim"

        assertEquals("Causa 80 de Dano Mágico.\n\nDepois cura.\nFim", text.toPlainText())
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
