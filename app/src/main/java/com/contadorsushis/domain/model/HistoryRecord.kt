package com.contadorsushis.domain.model

import java.time.LocalDate

/** Una cuenta guardada al reiniciar el contador. */
data class HistoryRecord(
    val id: Long,
    val count: Int,
    val achievedOn: LocalDate,
)

/**
 * El récord vigente: la cuenta más alta del historial. En un empate gana quien llegó primero.
 *
 * Se calcula en lugar de guardarse para que nunca contradiga al historial
 * (por ejemplo, después de eliminar un registro).
 */
fun List<HistoryRecord>.best(): HistoryRecord? =
    minWithOrNull(
        compareByDescending<HistoryRecord> { it.count }
            .thenBy { it.achievedOn }
            .thenBy { it.id },
    )
