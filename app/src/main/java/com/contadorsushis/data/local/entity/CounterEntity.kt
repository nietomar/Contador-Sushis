package com.contadorsushis.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** Tabla de una sola fila: solo existe un contador. */
@Entity(tableName = "counter")
data class CounterEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val count: Int,
    @ColumnInfo(name = "reached_on") val reachedOn: LocalDate?,
)
