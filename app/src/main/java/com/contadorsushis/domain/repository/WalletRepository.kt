package com.contadorsushis.domain.repository

import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    val coins: Flow<Int>

    suspend fun getCoins(): Int

    suspend fun saveCoins(coins: Int)
}
