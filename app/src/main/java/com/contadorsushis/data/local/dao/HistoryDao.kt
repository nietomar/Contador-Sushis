package com.contadorsushis.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.contadorsushis.data.local.entity.HistoryRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history_records ORDER BY achieved_on DESC, id DESC")
    fun observeAll(): Flow<List<HistoryRecordEntity>>

    @Query("SELECT * FROM history_records WHERE id = :id")
    suspend fun getById(id: Long): HistoryRecordEntity?

    @Insert
    suspend fun insert(record: HistoryRecordEntity)

    @Query("DELETE FROM history_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM history_records")
    suspend fun deleteAll()
}
