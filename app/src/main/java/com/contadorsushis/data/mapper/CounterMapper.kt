package com.contadorsushis.data.mapper

import com.contadorsushis.data.local.entity.CounterEntity
import com.contadorsushis.domain.model.Counter

/** La fila no existe hasta el primer toque; mientras tanto vale el contador inicial. */
fun CounterEntity?.toDomain(): Counter =
    if (this == null) Counter() else Counter(count = count, reachedOn = reachedOn)

fun Counter.toEntity(): CounterEntity = CounterEntity(count = count, reachedOn = reachedOn)
