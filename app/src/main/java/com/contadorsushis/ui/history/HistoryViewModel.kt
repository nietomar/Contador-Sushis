package com.contadorsushis.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contadorsushis.domain.model.HistoryRecord
import com.contadorsushis.domain.model.best
import com.contadorsushis.domain.repository.HistoryRepository
import com.contadorsushis.domain.usecase.RestoreRecordUseCase
import com.contadorsushis.ui.asUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Eliminar no tiene caso de uso propio: es una sola llamada al repositorio, sin reglas.
 * Restaurar sí, porque coordina el historial con el contador.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val restoreRecord: RestoreRecordUseCase,
) : ViewModel() {
    private val dialog = MutableStateFlow<HistoryDialog?>(null)

    private val _events = Channel<HistoryEvent>(Channel.BUFFERED)
    val events: Flow<HistoryEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<HistoryUiState> = combine(historyRepository.records, dialog) { records, dialog ->
        HistoryUiState(
            isLoading = false,
            records = records,
            bestRecordId = records.best()?.id,
            dialog = dialog,
        )
    }.asUiState(viewModelScope, initialValue = HistoryUiState())

    fun onClearClick() {
        dialog.value = HistoryDialog.ClearHistory
    }

    fun onOptionsClick(record: HistoryRecord) {
        dialog.value = HistoryDialog.RecordOptions(record)
    }

    fun onDeleteClick(record: HistoryRecord) {
        dialog.value = HistoryDialog.DeleteRecord(record)
    }

    fun onDialogDismiss() {
        dialog.value = null
    }

    fun onClearConfirm() {
        dialog.value = null
        viewModelScope.launch { historyRepository.clear() }
    }

    fun onDeleteConfirm(record: HistoryRecord) {
        dialog.value = null
        viewModelScope.launch { historyRepository.deleteRecord(record.id) }
    }

    fun onRestoreClick(record: HistoryRecord) {
        dialog.value = null
        viewModelScope.launch {
            restoreRecord(record.id)
            // Se avisa después de guardar: al salir de la pantalla se cancela viewModelScope.
            _events.send(HistoryEvent.RecordRestored)
        }
    }
}
