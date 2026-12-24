package com.contadorsushis.data.repository

import androidx.room.withTransaction
import com.contadorsushis.data.local.AppDatabase
import com.contadorsushis.domain.repository.TransactionRunner
import javax.inject.Inject

class RoomTransactionRunner @Inject constructor(
    private val database: AppDatabase,
) : TransactionRunner {
    override suspend fun <T> run(block: suspend () -> T): T = database.withTransaction(block)
}
