package com.contadorsushis.ui.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.contadorsushis.R
import com.contadorsushis.domain.model.BackgroundSkin
import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.model.SushiSkin

// Traduce cada artículo del dominio a lo que se ve en pantalla. Los `when` no llevan `else`
// a propósito: si agregas un artículo y olvidas su aspecto, el proyecto no compila.

val BackgroundSkin.color: Color
    get() = when (this) {
        BackgroundSkin.WASABI -> Color(0xFFBFDD8E)
        BackgroundSkin.JENGIBRE -> Color(0xFFF7B9B5)
        BackgroundSkin.YUZU -> Color(0xFFFFD65C)
        BackgroundSkin.RAMUNE -> Color(0xFF9DD4EE)
        BackgroundSkin.TARO -> Color(0xFFCDB9EC)
        BackgroundSkin.MISO -> Color(0xFFF0B27A)
    }

@get:DrawableRes
val SushiSkin.drawable: Int
    get() = when (this) {
        SushiSkin.SALMON -> R.drawable.sushi_salmon
        SushiSkin.PEPINO -> R.drawable.sushi_pepino
        SushiSkin.TAMAGO -> R.drawable.sushi_tamago
        SushiSkin.ATUN -> R.drawable.sushi_atun
        SushiSkin.AGUACATE -> R.drawable.sushi_aguacate
        SushiSkin.IKURA -> R.drawable.sushi_ikura
    }

@get:DrawableRes
val SoundSkin.icon: Int
    get() = when (this) {
        SoundSkin.BURBUJA -> R.drawable.ic_sound_burbuja
        SoundSkin.GOTA -> R.drawable.ic_sound_gota
        SoundSkin.TECLADO -> R.drawable.ic_sound_teclado
        SoundSkin.MADERA -> R.drawable.ic_sound_madera
        SoundSkin.CRUJIENTE -> R.drawable.ic_sound_crujiente
        SoundSkin.CUENCO -> R.drawable.ic_sound_cuenco
    }

@get:StringRes
val Cosmetic.displayName: Int
    get() = when (this) {
        BackgroundSkin.WASABI -> R.string.background_wasabi
        BackgroundSkin.JENGIBRE -> R.string.background_jengibre
        BackgroundSkin.YUZU -> R.string.background_yuzu
        BackgroundSkin.RAMUNE -> R.string.background_ramune
        BackgroundSkin.TARO -> R.string.background_taro
        BackgroundSkin.MISO -> R.string.background_miso
        SushiSkin.SALMON -> R.string.sushi_salmon
        SushiSkin.PEPINO -> R.string.sushi_pepino
        SushiSkin.TAMAGO -> R.string.sushi_tamago
        SushiSkin.ATUN -> R.string.sushi_atun
        SushiSkin.AGUACATE -> R.string.sushi_aguacate
        SushiSkin.IKURA -> R.string.sushi_ikura
        SoundSkin.BURBUJA -> R.string.sound_burbuja
        SoundSkin.GOTA -> R.string.sound_gota
        SoundSkin.TECLADO -> R.string.sound_teclado
        SoundSkin.MADERA -> R.string.sound_madera
        SoundSkin.CRUJIENTE -> R.string.sound_crujiente
        SoundSkin.CUENCO -> R.string.sound_cuenco
    }
