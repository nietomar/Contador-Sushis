package com.contadorsushis.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.contadorsushis.data.local.entity.EquipmentEntity
import com.contadorsushis.data.local.entity.UnlockedItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    @Query("SELECT item_id FROM unlocked_items")
    fun observeUnlockedIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM unlocked_items WHERE item_id = :itemId)")
    suspend fun isUnlocked(itemId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlocked(item: UnlockedItemEntity)

    @Query("SELECT * FROM equipment LIMIT 1")
    fun observeEquipment(): Flow<EquipmentEntity?>

    @Query("SELECT * FROM equipment LIMIT 1")
    suspend fun getEquipment(): EquipmentEntity?

    @Upsert
    suspend fun upsertEquipment(equipment: EquipmentEntity)
}
