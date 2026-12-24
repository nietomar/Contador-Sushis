package com.contadorsushis.domain.model

/**
 * Algo que se compra en la tienda y se usa desde el inventario.
 *
 * El dominio solo conoce el identificador y el precio. El color, el dibujo y el nombre visible
 * son asunto de la interfaz (ver `ui/model/CosmeticVisuals.kt`).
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
        val all: List<Cosmetic> get() = BackgroundSkin.entries + SushiSkin.entries
    }
}

enum class BackgroundSkin(override val id: String, override val price: Int) : Cosmetic {
    WASABI(id = "background_wasabi", price = 0),
    JENGIBRE(id = "background_jengibre", price = 0),
    YUZU(id = "background_yuzu", price = 5),
    RAMUNE(id = "background_ramune", price = 10),
    TARO(id = "background_taro", price = 20),
    MISO(id = "background_miso", price = 30),
}

enum class SushiSkin(override val id: String, override val price: Int) : Cosmetic {
    SALMON(id = "sushi_salmon", price = 0),
    PEPINO(id = "sushi_pepino", price = 0),
    TAMAGO(id = "sushi_tamago", price = 10),
    ATUN(id = "sushi_atun", price = 25),
    AGUACATE(id = "sushi_aguacate", price = 40),
    IKURA(id = "sushi_ikura", price = 60),
}
