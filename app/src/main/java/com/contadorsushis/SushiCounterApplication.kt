package com.contadorsushis

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Punto de arranque de Hilt: aquí nace el grafo de dependencias. */
@HiltAndroidApp
class SushiCounterApplication : Application()
