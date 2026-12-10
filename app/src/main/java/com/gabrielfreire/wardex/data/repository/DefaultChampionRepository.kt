package com.gabrielfreire.wardex.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.gabrielfreire.wardex.data.local.ChampionDao
import com.gabrielfreire.wardex.data.local.ChampionDetailEntity
import com.gabrielfreire.wardex.data.local.toDomain
import com.gabrielfreire.wardex.data.local.toEntity
import com.gabrielfreire.wardex.data.remote.ChampionRemoteDataSource
import com.gabrielfreire.wardex.data.remote.DataLanguageProvider
import com.gabrielfreire.wardex.data.remote.RemoteError
import com.gabrielfreire.wardex.data.remote.dto.ChampionDetailDto
import com.gabrielfreire.wardex.data.remote.toDomain
import com.gabrielfreire.wardex.data.remote.toFailureReason
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.ChampionDetail
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.domain.repository.ChampionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultChampionRepository @Inject constructor(
    private val remote: ChampionRemoteDataSource,
    private val dao: ChampionDao,
    private val json: Json,
    private val languageProvider: DataLanguageProvider,
) : ChampionRepository {

    /** Garante uma atualização de cada vez: a tela inicial e a de campeões podem pedir ao mesmo tempo. */
    private val refreshMutex = Mutex()

    override fun observeChampionCount(): Flow<Int> = dao.observeCount()

    override fun observeDataVersion(): Flow<String?> = dao.observeCacheInfo().map { it?.version }

    override fun observeChampions(): Flow<List<Champion>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeFirstChampions(count: Int): Flow<List<Champion>> =
        dao.observeFirst(count).map { entities -> entities.map { it.toDomain() } }

    override fun pagedChampions(skip: Int, pageSize: Int): Flow<PagingData<Champion>> = Pager(
        config = PagingConfig(pageSize = pageSize, enablePlaceholders = false),
        pagingSourceFactory = { dao.pagingSource(startPosition = skip) },
    ).flow.map { pagingData -> pagingData.map { it.toDomain() } }

    /** Baixa de novo quando sai um patch novo ou quando o idioma do aparelho muda. */
    override suspend fun refresh(): RefreshResult = refreshMutex.withLock { refreshCache() }

    private suspend fun refreshCache(): RefreshResult = try {
        val language = languageProvider.current()
        val latestVersion = remote.fetchLatestVersion()
        if (isCacheUpToDate(latestVersion, language)) {
            RefreshResult.UpToDate
        } else {
            val champions = remote.fetchChampions(latestVersion, language)
            if (champions.isEmpty()) {
                // Nunca troca um cache bom por uma lista vazia.
                RefreshResult.Failed(FailureReason.INVALID_DATA)
            } else {
                dao.replaceAll(
                    latestVersion,
                    language,
                    champions.mapIndexed { index, champion -> champion.toEntity(index) }
                )
                RefreshResult.Updated
            }
        }
    } catch (e: RemoteError) {
        RefreshResult.Failed(e.toFailureReason())
    }

    override fun observeChampionDetail(championId: String): Flow<ChampionDetail?> =
        dao.observeDetail(championId).map { it?.toDomainOrNull(json) }

    override suspend fun refreshChampionDetail(championId: String): RefreshResult = try {
        // Os detalhes seguem a versão e o idioma da lista salva, para a tela de detalhe combinar com a lista.
        val cacheInfo = dao.getCacheInfo()
        val version = cacheInfo?.version ?: remote.fetchLatestVersion()
        val language = cacheInfo?.language ?: languageProvider.current()
        val saved = dao.getDetail(championId)
        if (saved?.version == version && saved.toDomainOrNull(json) != null) {
            RefreshResult.UpToDate
        } else {
            val detail = remote.fetchChampionDetail(version, language, championId)
            dao.upsertDetail(
                ChampionDetailEntity(
                    id = championId,
                    version = version,
                    payload = json.encodeToString(ChampionDetailDto.serializer(), detail),
                ),
            )
            RefreshResult.Updated
        }
    } catch (e: RemoteError) {
        RefreshResult.Failed(e.toFailureReason())
    }

    private suspend fun isCacheUpToDate(latestVersion: String, language: String): Boolean {
        val info = dao.getCacheInfo()
        return info?.version == latestVersion && info.language == language && dao.count() > 0
    }
}

/** Um JSON salvo que não abre mais (ex.: o DTO mudou) conta como ausente e é baixado de novo. */
private fun ChampionDetailEntity.toDomainOrNull(json: Json): ChampionDetail? = try {
    json.decodeFromString(ChampionDetailDto.serializer(), payload).toDomain(version)
} catch (_: SerializationException) {
    null
}
