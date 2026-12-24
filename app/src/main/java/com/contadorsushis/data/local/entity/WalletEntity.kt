package com.contadorsushis.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla de una sola fila con las monedas del usuario. */
@Entity(tableName = "wallet")
data class WalletEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val coins: Int,
)
