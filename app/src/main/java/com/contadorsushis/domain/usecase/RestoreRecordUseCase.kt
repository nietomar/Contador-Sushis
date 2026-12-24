package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.Counter
import com.contadorsushis.domain.repository.CounterRepository
import com.contadorsushis.domain.repository.HistoryRepository
import com.contadorsushis.domain.repository.TransactionRunner
import javax.inject.Inject

/**
 * Devuelve el contador a la cuenta de un registro. El registro sigue en el historial
 * y las monedas no cambian, porque esos sushis ya las dieron en su momento.
 */
class RestoreRecordUseCase @Inject constructor(
    private val counterRepository: CounterRepository,
    private val historyRepository: HistoryRepository,
    private val transaction: TransactionRunner,
) {
    suspend operator fun invoke(recordId: Long) = transaction.run {
        val record = historyRepository.getRecord(recordId)
        if (record != null) {
            counterRepository.saveCounter(Counter(record.count, reachedOn = record.achievedOn))
        }
    }
}
