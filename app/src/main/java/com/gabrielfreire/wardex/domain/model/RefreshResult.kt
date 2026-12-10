package com.gabrielfreire.wardex.domain.model

/** Resultado de uma tentativa de atualizar o cache local a partir da API. */
sealed interface RefreshResult {
    /** Havia um patch novo (ou o cache estava vazio) e os dados foram baixados. */
    data object Updated : RefreshResult

    /** O cache já está na versão mais recente; nada foi baixado. */
    data object UpToDate : RefreshResult

    /** A atualização falhou. O cache anterior, se existir, continua intacto. */
    data class Failed(val reason: FailureReason) : RefreshResult
}

enum class FailureReason {
    /** Sem conexão, timeout ou falha de DNS. Vale tentar de novo. */
    NO_CONNECTION,

    /** O servidor respondeu com erro. */
    SERVER,

    /** A resposta veio em formato inesperado ou vazia. */
    INVALID_DATA,
}
