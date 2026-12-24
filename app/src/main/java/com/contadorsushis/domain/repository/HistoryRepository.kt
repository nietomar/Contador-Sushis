package com.contadorsushis.domain.repository

import com.contadorsushis.domain.model.HistoryRecord
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface HistoryRepository {
    /** Registros del más reciente al más antiguo. */
    val records: Flow<List<HistoryRecord>>

    suspend fun getRecord(id: Long): HistoryRecord?

    suspend fun addRecord(count: Int, achievedOn: LocalDate)

    suspend fun deleteRecord(id: Long)

    suspend fun clear()
}
