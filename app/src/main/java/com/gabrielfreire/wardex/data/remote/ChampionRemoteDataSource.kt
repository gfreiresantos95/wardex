package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.data.remote.dto.ChampionDetailDto
import com.gabrielfreire.wardex.di.IoDispatcher
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.Item
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Acesso ao Data Dragon (campeões e itens). Toda falha sai como [RemoteError].
 */
class ChampionRemoteDataSource @Inject constructor(
    private val api: DataDragonApi,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    /** Versão mais recente do patch (a primeira da lista). */
    suspend fun fetchLatestVersion(): String = safeCall {
        api.getVersions().firstOrNull()
            ?: throw RemoteError.InvalidResponse("Lista de versões vazia")
    }

    /** Todos os campeões da [version] no [language] (código do Data Dragon), na ordem da API. */
    suspend fun fetchChampions(version: String, language: String): List<Champion> = safeCall {
        api.getChampions(version, language).toDomain()
    }

    /**
     * Detalhes do campeão [championId] na [version] e no [language]. Devolve o DTO, e não o modelo de domínio,
     * porque o repository o guarda como veio da API e só converte na leitura.
     */
    suspend fun fetchChampionDetail(
        version: String,
        language: String,
        championId: String,
    ): ChampionDetailDto = safeCall {
        api.getChampionDetail(version, language, championId).data[championId]
            ?: throw RemoteError.InvalidResponse("Campeão $championId ausente na resposta")
    }

    /** Itens da loja do Summoner's Rift na [version] e no [language], na ordem da loja. */
    suspend fun fetchItems(version: String, language: String): List<Item> = safeCall {
        api.getItems(version, language).toDomain(version)
    }

    @Suppress("TooGenericExceptionCaught") // Qualquer falha inesperada vira RemoteError.
    private suspend fun <T> safeCall(block: suspend () -> T): T = withContext(ioDispatcher) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: RemoteError) {
            throw e
        } catch (e: HttpException) {
            throw RemoteError.Http(e.code(), e)
        } catch (e: IOException) {
            throw RemoteError.Network(e)
        } catch (e: SerializationException) {
            throw RemoteError.InvalidResponse("Resposta em formato inesperado", e)
        } catch (e: Exception) {
            throw RemoteError.InvalidResponse(e.message ?: "Erro inesperado", e)
        }
    }
}
