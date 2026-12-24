package com.contadorsushis.di

import android.content.Context
import androidx.room.Room
import com.contadorsushis.data.local.AppDatabase
import com.contadorsushis.data.local.dao.CounterDao
import com.contadorsushis.data.local.dao.HistoryDao
import com.contadorsushis.data.local.dao.InventoryDao
import com.contadorsushis.data.local.dao.WalletDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME).build()

    @Provides
    fun provideCounterDao(database: AppDatabase): CounterDao = database.counterDao()

    @Provides
    fun provideWalletDao(database: AppDatabase): WalletDao = database.walletDao()

    @Provides
    fun provideInventoryDao(database: AppDatabase): InventoryDao = database.inventoryDao()

    @Provides
    fun provideHistoryDao(database: AppDatabase): HistoryDao = database.historyDao()
}
