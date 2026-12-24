package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.Counter
import com.contadorsushis.domain.repository.CounterRepository
import com.contadorsushis.domain.repository.TransactionRunner
import com.contadorsushis.domain.repository.WalletRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Suma un sushi al contador y da una moneda. */
class IncrementCounterUseCase @Inject constructor(
    private val counterRepository: CounterRepository,
    private val walletRepository: WalletRepository,
    private val transaction: TransactionRunner,
    private val clock: Clock,
) {
    suspend operator fun invoke() = transaction.run {
        val count = counterRepository.getCounter().count
        counterRepository.saveCounter(Counter(count + 1, reachedOn = LocalDate.now(clock)))
        walletRepository.saveCoins(walletRepository.getCoins() + 1)
    }
}
