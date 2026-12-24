package com.contadorsushis.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un artículo comprado. Los gratuitos no se guardan aquí. */
@Entity(tableName = "unlocked_items")
data class UnlockedItemEntity(
    @PrimaryKey @ColumnInfo(name = "item_id") val itemId: String,
)
