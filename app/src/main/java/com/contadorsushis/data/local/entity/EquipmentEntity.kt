package com.contadorsushis.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla de una sola fila con los artículos en uso. */
@Entity(tableName = "equipment")
data class EquipmentEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    @ColumnInfo(name = "background_id") val backgroundId: String,
    @ColumnInfo(name = "sushi_id") val sushiId: String,
)
