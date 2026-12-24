package com.contadorsushis.data.repository

import com.contadorsushis.data.local.dao.HistoryDao
import com.contadorsushis.data.local.entity.HistoryRecordEntity
import com.contadorsushis.data.mapper.toDomain
import com.contadorsushis.domain.model.HistoryRecord
import com.contadorsushis.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class RoomHistoryRepository @Inject constructor(
    private val dao: HistoryDao,
) : HistoryRepository {
    override val records: Flow<List<HistoryRecord>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getRecord(id: Long): HistoryRecord? = dao.getById(id)?.toDomain()

    override suspend fun addRecord(count: Int, achievedOn: LocalDate) =
        dao.insert(HistoryRecordEntity(count = count, achievedOn = achievedOn))

    override suspend fun deleteRecord(id: Long) = dao.deleteById(id)

    override suspend fun clear() = dao.deleteAll()
}
