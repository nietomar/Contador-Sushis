package com.contadorsushis.data.repository

import com.contadorsushis.data.local.dao.InventoryDao
import com.contadorsushis.data.local.entity.UnlockedItemEntity
import com.contadorsushis.data.mapper.toDomain
import com.contadorsushis.data.mapper.toEntity
import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.Equipment
import com.contadorsushis.domain.repository.InventoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomInventoryRepository @Inject constructor(
    private val dao: InventoryDao,
) : InventoryRepository {
    override val unlocked: Flow<Set<Cosmetic>> = dao.observeUnlockedIds().map { purchasedIds ->
        Cosmetic.all.filterTo(mutableSetOf()) { it.isFree || it.id in purchasedIds }
    }

    override val equipment: Flow<Equipment> = dao.observeEquipment().map { it.toDomain() }

    override suspend fun isUnlocked(item: Cosmetic): Boolean = item.isFree || dao.isUnlocked(item.id)

    override suspend fun unlock(item: Cosmetic) = dao.insertUnlocked(UnlockedItemEntity(item.id))

    override suspend fun getEquipment(): Equipment = dao.getEquipment().toDomain()

    override suspend fun saveEquipment(equipment: Equipment) = dao.upsertEquipment(equipment.toEntity())
}
