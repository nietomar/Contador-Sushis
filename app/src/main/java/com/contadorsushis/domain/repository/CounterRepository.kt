package com.contadorsushis.domain.repository

import com.contadorsushis.domain.model.Counter
import kotlinx.coroutines.flow.Flow

interface CounterRepository {
    /** Emite la cuenta actual y cada cambio posterior. */
    val counter: Flow<Counter>

    suspend fun getCounter(): Counter

    suspend fun saveCounter(counter: Counter)
}
