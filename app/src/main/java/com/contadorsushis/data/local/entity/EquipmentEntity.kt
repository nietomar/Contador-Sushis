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
    // Se agregó en la versión 2: el valor por defecto es el que reciben las filas que ya existían.
    @ColumnInfo(name = "sound_id", defaultValue = "sound_burbuja") val soundId: String,
)
