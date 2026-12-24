package com.contadorsushis.data.local

import androidx.room.TypeConverter
import java.time.LocalDate

/** Room no sabe guardar fechas: se convierten a días transcurridos desde 1970. */
class Converters {
    @TypeConverter
    fun toEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun fromEpochDay(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)
}
