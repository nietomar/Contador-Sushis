package com.contadorsushis.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.contadorsushis.R

private val BagelFatOne = FontFamily(Font(R.font.bagel_fat_one_regular, FontWeight.Normal))

private val ZenMaruGothic = FontFamily(
    Font(R.font.zen_maru_gothic_bold, FontWeight.Bold),
    Font(R.font.zen_maru_gothic_black, FontWeight.Black),
)

// Figma centra el texto dentro de la altura de línea; Compose, por defecto, la recorta.
private val FigmaLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

// Bagel Fat One es más alta que la altura de línea del diseño y Compose no la recorta, así que
// los márgenes junto a los títulos son unos 2-4 dp menores que en el Figma.
private fun title(size: TextUnit, lineHeight: TextUnit) = TextStyle(
    fontFamily = BagelFatOne,
    fontWeight = FontWeight.Normal,
    fontSize = size,
    lineHeight = lineHeight,
    lineHeightStyle = FigmaLineHeight,
)

private fun text(weight: FontWeight, size: TextUnit, lineHeight: TextUnit) = TextStyle(
    fontFamily = ZenMaruGothic,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    lineHeightStyle = FigmaLineHeight,
)

internal val AppTypography = Typography(
    displayLarge = title(88.sp, 88.sp), // número del contador
    headlineLarge = title(34.sp, 40.sp), // número en el historial
    headlineMedium = title(28.sp, 34.sp), // título de pantalla
    headlineSmall = title(24.sp, 30.sp), // título de modal
    titleLarge = title(22.sp, 26.sp), // monedas
    titleMedium = title(20.sp, 26.sp), // sección y pestaña
    bodyLarge = text(FontWeight.Bold, 16.sp, 24.sp),
    labelLarge = text(FontWeight.Black, 18.sp, 26.sp), // botón
    labelMedium = text(FontWeight.Black, 14.sp, 20.sp), // detalle de artículo
)
