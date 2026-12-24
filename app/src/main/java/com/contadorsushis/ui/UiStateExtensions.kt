package com.contadorsushis.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

private const val STOP_TIMEOUT_MILLIS = 5_000L

/**
 * Convierte un flujo en el estado de una pantalla. Deja de escuchar 5 s después de que nadie lo
 * observa: suficiente para sobrevivir a un cambio de configuración sin volver a cargar.
 */
internal fun <T> Flow<T>.asUiState(scope: CoroutineScope, initialValue: T): StateFlow<T> =
    stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), initialValue)
