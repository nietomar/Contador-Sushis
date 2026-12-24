package com.contadorsushis.data.repository

import com.contadorsushis.data.local.dao.CounterDao
import com.contadorsushis.data.mapper.toDomain
import com.contadorsushis.data.mapper.toEntity
import com.contadorsushis.domain.model.Counter
import com.contadorsushis.domain.repository.CounterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomCounterRepository @Inject constructor(
    private val dao: CounterDao,
) : CounterRepository {
    override val counter: Flow<Counter> = dao.observe().map { it.toDomain() }

    override suspend fun getCounter(): Counter = dao.get().toDomain()

    override suspend fun saveCounter(counter: Counter) = dao.upsert(counter.toEntity())
}
