package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.repository.InventoryRepository
import com.contadorsushis.domain.repository.TransactionRunner
import javax.inject.Inject

/** Pone en uso un fondo, un sushi o un sonido, siempre que esté desbloqueado. */
class EquipCosmeticUseCase @Inject constructor(
    private val inventoryRepository: InventoryRepository,
    private val transaction: TransactionRunner,
) {
    suspend operator fun invoke(item: Cosmetic) = transaction.run {
        if (inventoryRepository.isUnlocked(item)) {
            inventoryRepository.saveEquipment(inventoryRepository.getEquipment().with(item))
        }
    }
}
