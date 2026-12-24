package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.Counter
import com.contadorsushis.domain.repository.CounterRepository
import com.contadorsushis.domain.repository.HistoryRepository
import com.contadorsushis.domain.repository.TransactionRunner
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Guarda la cuenta actual en el historial y deja el contador en 0. Las monedas se conservan. */
class ResetCounterUseCase @Inject constructor(
    private val counterRepository: CounterRepository,
    private val historyRepository: HistoryRepository,
    private val transaction: TransactionRunner,
    private val clock: Clock,
) {
    suspend operator fun invoke() = transaction.run {
        val counter = counterRepository.getCounter()
        if (!counter.isEmpty) {
            historyRepository.addRecord(
                count = counter.count,
                achievedOn = counter.reachedOn ?: LocalDate.now(clock),
            )
            counterRepository.saveCounter(Counter())
        }
    }
}
