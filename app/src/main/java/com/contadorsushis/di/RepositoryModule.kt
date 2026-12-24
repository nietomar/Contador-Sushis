package com.contadorsushis.di

import com.contadorsushis.data.repository.DataStoreSettingsRepository
import com.contadorsushis.data.repository.RoomCounterRepository
import com.contadorsushis.data.repository.RoomHistoryRepository
import com.contadorsushis.data.repository.RoomInventoryRepository
import com.contadorsushis.data.repository.RoomTransactionRunner
import com.contadorsushis.data.repository.RoomWalletRepository
import com.contadorsushis.domain.repository.CounterRepository
import com.contadorsushis.domain.repository.HistoryRepository
import com.contadorsushis.domain.repository.InventoryRepository
import com.contadorsushis.domain.repository.SettingsRepository
import com.contadorsushis.domain.repository.TransactionRunner
import com.contadorsushis.domain.repository.WalletRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Une cada contrato del dominio con su implementación. Es el único lugar que conoce ambos. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindCounterRepository(implementation: RoomCounterRepository): CounterRepository

    @Binds
    @Singleton
    abstract fun bindWalletRepository(implementation: RoomWalletRepository): WalletRepository

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(implementation: RoomHistoryRepository): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindInventoryRepository(implementation: RoomInventoryRepository): InventoryRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(implementation: DataStoreSettingsRepository): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRunner(implementation: RoomTransactionRunner): TransactionRunner
}
