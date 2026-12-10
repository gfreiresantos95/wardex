package com.gabrielfreire.wardex.ui.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalResources
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.FailureReason

/**
 * Avisa por snackbar quando a atualização falha mas há dados salvos na tela. [onDismiss] é chamado quando a
 * snackbar some, e [onRetry] também quando o usuário toca em "Tentar novamente".
 */
@Composable
fun RefreshErrorSnackbar(
    refreshError: FailureReason?,
    snackbarHostState: SnackbarHostState,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val resources = LocalResources.current
    val currentOnRetry by rememberUpdatedState(onRetry)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    LaunchedEffect(refreshError) {
        if (refreshError == null) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = resources.getString(refreshError.refreshMessage()),
            actionLabel = resources.getString(R.string.action_retry),
            duration = SnackbarDuration.Long,
        )
        currentOnDismiss()
        if (result == SnackbarResult.ActionPerformed) currentOnRetry()
    }
}
