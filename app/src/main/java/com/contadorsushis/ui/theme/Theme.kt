package com.contadorsushis.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Opacidad de los botones deshabilitados en el Figma. */
const val DISABLED_ALPHA = 0.42f

/**
 * Tema de la app.
 *
 * @param background color de fondo que el usuario tiene en uso. Se publica como
 * `MaterialTheme.colorScheme.background`, así ninguna pantalla necesita recibirlo.
 */
@Composable
fun SushiCounterTheme(background: Color, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink,
            onPrimary = Rice,
            background = background,
            onBackground = Ink,
            surface = Rice,
            onSurface = Ink,
            surfaceVariant = RiceSunken,
            onSurfaceVariant = InkSoft,
            outlineVariant = RiceLine,
            error = RecordRed,
            onError = Rice,
            scrim = Veil,
        ),
        typography = AppTypography,
        content = content,
    )
}
