package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.best
import com.contadorsushis.domain.repository.CounterRepository
import com.contadorsushis.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/**
 * Avisa si la cuenta actual supera el récord anterior.
 *
 * Con el historial vacío todavía no hay récord que superar, así que emite `false`.
 */
class ObserveIsNewRecordUseCase @Inject constructor(
    private val counterRepository: CounterRepository,
    private val historyRepository: HistoryRepository,
) {
    operator fun invoke(): Flow<Boolean> =
        combine(counterRepository.counter, historyRepository.records) { counter, records ->
            val previousBest = records.best()
            previousBest != null && counter.count > previousBest.count
        }.distinctUntilChanged()
}
