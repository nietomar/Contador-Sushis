package com.contadorsushis.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.contadorsushis.data.local.entity.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet LIMIT 1")
    fun observe(): Flow<WalletEntity?>

    @Query("SELECT * FROM wallet LIMIT 1")
    suspend fun get(): WalletEntity?

    @Upsert
    suspend fun upsert(wallet: WalletEntity)
}
