package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.Counter
import com.contadorsushis.domain.repository.CounterRepository
import com.contadorsushis.domain.repository.TransactionRunner
import com.contadorsushis.domain.repository.WalletRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/**
 * Resta un sushi y quita la moneda que dio. En 0 no hace nada.
 *
 * Las monedas tampoco bajan de 0: si ya se gastaron, solo baja el contador.
 */
class DecrementCounterUseCase @Inject constructor(
    private val counterRepository: CounterRepository,
    private val walletRepository: WalletRepository,
    private val transaction: TransactionRunner,
    private val clock: Clock,
) {
    suspend operator fun invoke() = transaction.run {
        val counter = counterRepository.getCounter()
        if (!counter.isEmpty) {
            counterRepository.saveCounter(Counter(counter.count - 1, reachedOn = LocalDate.now(clock)))
            walletRepository.saveCoins((walletRepository.getCoins() - 1).coerceAtLeast(0))
        }
    }
}
