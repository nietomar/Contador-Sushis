package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.PurchaseResult
import com.contadorsushis.domain.repository.InventoryRepository
import com.contadorsushis.domain.repository.TransactionRunner
import com.contadorsushis.domain.repository.WalletRepository
import javax.inject.Inject

/** Cobra un artículo y lo desbloquea. Si no alcanza, no cambia nada y dice cuánto falta. */
class PurchaseCosmeticUseCase @Inject constructor(
    private val inventoryRepository: InventoryRepository,
    private val walletRepository: WalletRepository,
    private val transaction: TransactionRunner,
) {
    suspend operator fun invoke(item: Cosmetic): PurchaseResult = transaction.run {
        val coins = walletRepository.getCoins()
        when {
            inventoryRepository.isUnlocked(item) -> PurchaseResult.AlreadyUnlocked
            coins < item.price -> PurchaseResult.NotEnoughCoins(missing = item.price - coins)
            else -> {
                walletRepository.saveCoins(coins - item.price)
                inventoryRepository.unlock(item)
                PurchaseResult.Success
            }
        }
    }
}
