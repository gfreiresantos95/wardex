package com.gabrielfreire.wardex.data.remote

/** Falhas da camada de rede, já classificadas para a UI decidir a mensagem e se vale tentar de novo. */
sealed class RemoteError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** Sem conexão, timeout ou falha de DNS. */
    class Network(cause: Throwable) : RemoteError("Falha de conexão", cause)

    /** O servidor respondeu com status de erro. */
    class Http(val code: Int, cause: Throwable? = null) : RemoteError("Erro HTTP $code", cause)

    /** A resposta não tem o formato esperado. */
    class InvalidResponse(message: String, cause: Throwable? = null) : RemoteError(message, cause)
}
