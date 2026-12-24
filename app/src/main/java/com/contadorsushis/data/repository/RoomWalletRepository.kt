package com.contadorsushis.data.repository

import com.contadorsushis.data.local.dao.WalletDao
import com.contadorsushis.data.local.entity.WalletEntity
import com.contadorsushis.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomWalletRepository @Inject constructor(
    private val dao: WalletDao,
) : WalletRepository {
    override val coins: Flow<Int> = dao.observe().map { it?.coins ?: 0 }

    override suspend fun getCoins(): Int = dao.get()?.coins ?: 0

    override suspend fun saveCoins(coins: Int) = dao.upsert(WalletEntity(coins = coins))
}
