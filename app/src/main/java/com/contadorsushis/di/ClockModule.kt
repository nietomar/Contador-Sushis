package com.contadorsushis.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/** El reloj se inyecta para que las pruebas puedan fijar la fecha. */
@Module
@InstallIn(SingletonComponent::class)
object ClockModule {
    @Provides
    fun provideClock(): Clock = DeviceClock

    /** `Clock.systemDefaultZone()` fija la zona horaria al crearse; este la consulta cada vez. */
    private object DeviceClock : Clock() {
        override fun getZone(): ZoneId = ZoneId.systemDefault()
        override fun withZone(zone: ZoneId): Clock = system(zone)
        override fun instant(): Instant = Instant.now()
    }
}
