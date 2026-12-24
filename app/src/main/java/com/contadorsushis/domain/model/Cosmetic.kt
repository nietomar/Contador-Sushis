package com.contadorsushis.domain.model

/**
 * Algo que se compra en la tienda y se usa desde la tienda o el inventario.
 *
 * El dominio solo conoce el identificador y el precio. El color, el dibujo y el nombre visible
 * son asunto de la interfaz (ver `ui/model/CosmeticVisuals.kt`), y el archivo de cada sonido, de
 * quien lo reproduce (ver `data/audio/SoundPoolPlayer.kt`).
 *
 * @property id clave que se guarda en la base de datos. No la cambies una vez publicada la app.
 * @property price precio en monedas. Con precio 0 el artículo viene desbloqueado de inicio.
 */
sealed interface Cosmetic {
    val id: String
    val price: Int

    val isFree: Boolean get() = price == 0

    companion object {
        // Con `get()` y no con `=`: al cargar un enum se carga antes esta interfaz, y en ese
        // momento sus `entries` todavía no existen.
        val all: List<Cosmetic> get() = BackgroundSkin.entries + SushiSkin.entries + SoundSkin.entries
    }
}

enum class BackgroundSkin(override val id: String, override val price: Int) : Cosmetic {
    WASABI(id = "background_wasabi", price = 0),
    JENGIBRE(id = "background_jengibre", price = 0),
    YUZU(id = "background_yuzu", price = 25),
    RAMUNE(id = "background_ramune", price = 50),
    TARO(id = "background_taro", price = 100),
    MISO(id = "background_miso", price = 150),
}

enum class SushiSkin(override val id: String, override val price: Int) : Cosmetic {
    SALMON(id = "sushi_salmon", price = 0),
    PEPINO(id = "sushi_pepino", price = 0),
    TAMAGO(id = "sushi_tamago", price = 50),
    ATUN(id = "sushi_atun", price = 125),
    AGUACATE(id = "sushi_aguacate", price = 200),
    IKURA(id = "sushi_ikura", price = 300),
}

/** Lo que suena al tocar el sushi. */
enum class SoundSkin(override val id: String, override val price: Int) : Cosmetic {
    BURBUJA(id = "sound_burbuja", price = 0),
    GOTA(id = "sound_gota", price = 40),
    TECLADO(id = "sound_teclado", price = 75),
    MADERA(id = "sound_madera", price = 120),
    CRUJIENTE(id = "sound_crujiente", price = 180),
    CUENCO(id = "sound_cuenco", price = 250),
}
