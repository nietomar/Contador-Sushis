package com.contadorsushis.ui.history

import com.contadorsushis.domain.model.HistoryRecord

data class HistoryUiState(
    val isLoading: Boolean = true,
    val records: List<HistoryRecord> = emptyList(),
    val bestRecordId: Long? = null,
    val dialog: HistoryDialog? = null,
)

/** El modal abierto. Al ser un solo valor, nunca puede haber dos a la vez. */
sealed interface HistoryDialog {
    data object ClearHistory : HistoryDialog
    data class RecordOptions(val record: HistoryRecord) : HistoryDialog
    data class DeleteRecord(val record: HistoryRecord) : HistoryDialog
}

/** Algo que ocurre una vez, a diferencia del estado, que permanece. */
sealed interface HistoryEvent {
    data object RecordRestored : HistoryEvent
}
