package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.data.remote.dto.ChampionDetailResponseDto
import com.gabrielfreire.wardex.data.remote.dto.ChampionListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

/** Endpoints do Data Dragon. Não exigem autenticação. */
interface DataDragonApi {
    /** Versões publicadas, da mais recente para a mais antiga. */
    @GET("api/versions.json")
    suspend fun getVersions(): List<String>

    /** Todos os campeões de uma versão, sem paginação. */
    @GET("cdn/{version}/data/{language}/champion.json")
    suspend fun getChampions(
        @Path("version") version: String,
        @Path("language") language: String,
    ): ChampionListResponseDto

    /** Detalhes de um campeão: história, habilidades, skins e dicas. */
    @GET("cdn/{version}/data/{language}/champion/{id}.json")
    suspend fun getChampionDetail(
        @Path("version") version: String,
        @Path("language") language: String,
        @Path("id") championId: String,
    ): ChampionDetailResponseDto
}
