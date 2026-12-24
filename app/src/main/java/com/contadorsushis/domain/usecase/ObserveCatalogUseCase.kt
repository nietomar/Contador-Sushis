package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.BackgroundSkin
import com.contadorsushis.domain.model.Catalog
import com.contadorsushis.domain.model.CatalogItem
import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.Equipment
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.model.SushiSkin
import com.contadorsushis.domain.repository.InventoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** Catálogo con lo que está desbloqueado y en uso. Lo comparten la tienda y el inventario. */
class ObserveCatalogUseCase @Inject constructor(
    private val inventoryRepository: InventoryRepository,
) {
    operator fun invoke(): Flow<Catalog> =
        combine(inventoryRepository.unlocked, inventoryRepository.equipment) { unlocked, equipment ->
            Catalog(
                backgrounds = BackgroundSkin.entries.map { it.toCatalogItem(unlocked, equipment) },
                sushis = SushiSkin.entries.map { it.toCatalogItem(unlocked, equipment) },
                sounds = SoundSkin.entries.map { it.toCatalogItem(unlocked, equipment) },
            )
        }

    private fun <T : Cosmetic> T.toCatalogItem(unlocked: Set<Cosmetic>, equipment: Equipment) =
        CatalogItem(
            cosmetic = this,
            isUnlocked = this in unlocked,
            isInUse = equipment.isUsing(this),
        )
}
