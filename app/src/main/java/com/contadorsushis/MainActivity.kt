package com.contadorsushis

import android.graphics.Color
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.contadorsushis.ui.model.color
import com.contadorsushis.ui.navigation.AppNavHost
import com.contadorsushis.ui.theme.SushiCounterTheme
import dagger.hilt.android.AndroidEntryPoint

/** Única actividad de la app. Las pantallas son destinos de [AppNavHost]. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Todos los fondos son claros, así que los iconos del sistema siempre van oscuros.
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        // Los botones físicos ajustan el volumen de los sonidos aunque no esté sonando ninguno.
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContent {
            val background by viewModel.background.collectAsStateWithLifecycle()
            // Hasta leer el fondo guardado no se dibuja nada, para que no parpadee otro color.
            background?.let { skin ->
                SushiCounterTheme(background = skin.color) { AppNavHost() }
            }
        }
    }
}
