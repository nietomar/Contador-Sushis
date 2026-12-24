package com.contadorsushis.domain.repository

import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.Equipment
import kotlinx.coroutines.flow.Flow

interface InventoryRepository {
    /** Artículos disponibles para usar: los gratuitos y los comprados. */
    val unlocked: Flow<Set<Cosmetic>>

    val equipment: Flow<Equipment>

    suspend fun isUnlocked(item: Cosmetic): Boolean

    suspend fun unlock(item: Cosmetic)

    suspend fun getEquipment(): Equipment

    suspend fun saveEquipment(equipment: Equipment)
}
