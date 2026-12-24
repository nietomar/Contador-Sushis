package com.contadorsushis.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.contadorsushis.data.local.dao.CounterDao
import com.contadorsushis.data.local.dao.HistoryDao
import com.contadorsushis.data.local.dao.InventoryDao
import com.contadorsushis.data.local.dao.WalletDao
import com.contadorsushis.data.local.entity.CounterEntity
import com.contadorsushis.data.local.entity.EquipmentEntity
import com.contadorsushis.data.local.entity.HistoryRecordEntity
import com.contadorsushis.data.local.entity.UnlockedItemEntity
import com.contadorsushis.data.local.entity.WalletEntity

@Database(
    entities = [
        CounterEntity::class,
        WalletEntity::class,
        EquipmentEntity::class,
        UnlockedItemEntity::class,
        HistoryRecordEntity::class,
    ],
    version = 2,
    // Room compara los esquemas guardados en `app/schemas` y escribe solo la migración.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun counterDao(): CounterDao
    abstract fun walletDao(): WalletDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun historyDao(): HistoryDao

    companion object {
        const val NAME = "contador_sushis.db"
    }
}
