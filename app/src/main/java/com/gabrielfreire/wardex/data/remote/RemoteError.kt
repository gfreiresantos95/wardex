package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.domain.model.FailureReason

/** Falhas da camada de rede, já classificadas para a UI decidir a mensagem e se vale tentar de novo. */
sealed class RemoteError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** Sem conexão, timeout ou falha de DNS. */
    class Network(cause: Throwable) : RemoteError("Falha de conexão", cause)

    /** O servidor respondeu com status de erro. */
    class Http(val code: Int, cause: Throwable? = null) : RemoteError("Erro HTTP $code", cause)

    /** A resposta não tem o formato esperado. */
    class InvalidResponse(message: String, cause: Throwable? = null) : RemoteError(message, cause)
}

/** Motivo de falha mostrado pelas camadas de cima, que não conhecem os erros de rede. */
fun RemoteError.toFailureReason(): FailureReason = when (this) {
    is RemoteError.Network -> FailureReason.NO_CONNECTION
    is RemoteError.Http -> FailureReason.SERVER
    is RemoteError.InvalidResponse -> FailureReason.INVALID_DATA
}
