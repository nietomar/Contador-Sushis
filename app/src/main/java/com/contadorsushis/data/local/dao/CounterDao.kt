package com.contadorsushis.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.contadorsushis.data.local.entity.CounterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CounterDao {
    @Query("SELECT * FROM counter LIMIT 1")
    fun observe(): Flow<CounterEntity?>

    @Query("SELECT * FROM counter LIMIT 1")
    suspend fun get(): CounterEntity?

    @Upsert
    suspend fun upsert(counter: CounterEntity)
}
