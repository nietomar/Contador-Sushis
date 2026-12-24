package com.contadorsushis.data.mapper

import com.contadorsushis.data.local.entity.HistoryRecordEntity
import com.contadorsushis.domain.model.HistoryRecord

fun HistoryRecordEntity.toDomain(): HistoryRecord =
    HistoryRecord(id = id, count = count, achievedOn = achievedOn)
