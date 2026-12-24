package com.contadorsushis.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import com.contadorsushis.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Recorre la app completa (Hilt, Room, navegación y pantallas) como lo haría una persona. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AppFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun `en cero los botones están deshabilitados y al volver a cero otra vez`() {
        waitFor(hasText("0"))
        button("Restar 1 sushi").assertIsNotEnabled()
        button("Reiniciar contador").assertIsNotEnabled()

        tapSushi(times = 1)
        button("Restar 1 sushi").assertIsEnabled()
        button("Reiniciar contador").assertIsEnabled()

        tap("Restar 1 sushi")
        waitFor(hasText("0"))
        waitFor(hasContentDescription("0 monedas"))
        button("Restar 1 sushi").assertIsNotEnabled()
    }

    @Test
    fun `el modal de reiniciar se puede cerrar sin perder la cuenta`() {
        tapSushi(times = 2)

        listOf<() -> Unit>({ tap("Cerrar") }, { tapText("No") }).forEach { close ->
            tap("Reiniciar contador")
            waitFor(hasText("Tu cuenta actual se guardará en el historial."))
            close()
            waitUntilGone(hasText("Tu cuenta actual se guardará en el historial."))
            compose.onNodeWithText("2").assertExists()
        }
    }

    @Test
    fun `reiniciar, superar el récord, restaurar y eliminar`() {
        tapSushi(times = 2)
        resetCounter()

        // Al igualar el récord todavía no aparece; al superarlo, sí.
        tapSushi(times = 2)
        compose.onNodeWithText("RÉCORD").assertDoesNotExist()
        tapSushi(times = 1, from = 2)
        waitFor(hasText("RÉCORD"))
        resetCounter()

        tap("Historial")
        waitFor(hasContentDescription("Opciones del registro de 3"))
        compose.onNodeWithText("RÉCORD").assertExists()

        tap("Opciones del registro de 2")
        waitFor(hasText("2 sushis"))
        tapText("Restaurar")
        waitFor(hasContentDescription("5 monedas"))
        compose.onNodeWithText("2").assertExists()

        tap("Historial")
        waitFor(hasContentDescription("Opciones del registro de 3"))
        tap("Opciones del registro de 3")
        waitFor(hasText("Eliminar"))
        tapText("Eliminar")
        waitFor(hasText("¿Estás seguro de que quieres eliminar este registro?"))
        tapText("Sí")
        waitUntilGone(hasContentDescription("Opciones del registro de 3"))
        compose.onNodeWithContentDescription("Opciones del registro de 2").assertExists()

        tap("Eliminar historial")
        waitFor(hasText("¿Estás seguro de que quieres eliminar el historial?"))
        tapText("Sí")
        waitFor(hasText("Aún no hay registros"))
        button("Eliminar historial").assertIsNotEnabled()
    }

    @Test
    fun `comprar en la tienda y usarlo desde el inventario`() {
        earnCoins(26)
        tap("Tienda")
        waitFor(hasText("Yuzu"))

        tapText("Ramune")
        waitFor(hasText("Te faltan 24 monedas"))

        tapText("Yuzu")
        waitFor(hasContentDescription("1 moneda"))

        tapText("Inventario")
        waitFor(hasText("En uso"))
        compose.onNodeWithText("Ramune").assertDoesNotExist()
        tapText("Yuzu")
        waitFor(hasText("Yuzu") and hasText("En uso"))
        compose.onNode(hasText("Wasabi") and hasText("Usar")).assertExists()

        tap("Volver")
        waitFor(hasContentDescription("Restar 1 sushi"))
    }

    @Test
    fun `en la tienda, comprar no pone en uso y tocar lo comprado sí`() {
        earnCoins(25)
        tap("Tienda")
        waitFor(hasText("Wasabi") and hasText("En uso"))

        tapText("Yuzu")
        waitFor(hasText("Yuzu") and hasText("Usar"))
        compose.onNode(hasText("Wasabi") and hasText("En uso")).assertExists()

        tapText("Yuzu")
        waitFor(hasText("Yuzu") and hasText("En uso"))
        compose.onNode(hasText("Wasabi") and hasText("Usar")).assertExists()
        compose.onNodeWithContentDescription("0 monedas").assertExists()
    }

    @Test
    fun `comprar un sonido y ponerlo en uso`() {
        earnCoins(40)
        tap("Tienda")
        waitFor(hasScrollToNodeAction())
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Cuenco"))

        tap("Escuchar Gota")
        compose.onNode(hasText("Gota") and hasContentDescription("40 monedas")).assertExists()

        tapText("Gota")
        waitFor(hasText("Gota") and hasText("Usar"))
        tapText("Gota")
        waitFor(hasText("Gota") and hasText("En uso"))
    }

    @Test
    fun `la guía desaparece con el primer toque y no vuelve al reiniciar`() {
        waitFor(hasText(HINT))
        tapSushi(times = 1)
        waitUntilGone(hasText(HINT))

        resetCounter()
        compose.onNodeWithText(HINT).assertDoesNotExist()
    }

    @Test
    fun `el volumen al mínimo cambia el icono y se recuerda`() {
        waitFor(hasContentDescription("Ajustar volumen"))
        tap("Ajustar volumen")
        waitFor(hasContentDescription("Volumen"))
        button("Volumen").performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
        waitFor(hasContentDescription("Ajustar volumen, en silencio"))

        compose.activityRule.scenario.recreate()
        waitFor(hasContentDescription("Ajustar volumen, en silencio"))
    }

    @Test
    fun `las monedas llevan a Próximamente`() {
        waitFor(hasContentDescription("0 monedas"))
        tap("0 monedas")
        waitFor(hasText("Próximamente"))
        tap("Volver")
        waitFor(hasContentDescription("Reiniciar contador"))
    }

    private fun tapSushi(times: Int, from: Int = 0) = repeat(times) { index ->
        waitFor(hasText("${from + index}"))
        compose.onNodeWithText("${from + index}").performClick()
        waitFor(hasText("${from + index + 1}"))
    }

    /** Toques seguidos, sin esperar a que se guarde cada uno. */
    private fun earnCoins(amount: Int) {
        val sushi = SemanticsMatcher("sushi") {
            it.config.getOrNull(SemanticsActions.OnClick)?.label == "Sumar 1 sushi"
        }
        waitFor(sushi)
        repeat(amount) { compose.onNode(sushi).performClick() }
        waitFor(hasContentDescription("$amount monedas"))
    }

    private fun resetCounter() {
        tap("Reiniciar contador")
        waitFor(hasText("Sí"))
        tapText("Sí")
        waitFor(hasText("0"))
    }

    private fun button(description: String) = compose.onNodeWithContentDescription(description)
    private fun tap(description: String) { button(description).performClick() }
    private fun tapText(text: String) { compose.onNodeWithText(text).performClick() }
    private fun waitFor(matcher: SemanticsMatcher) = compose.waitUntilAtLeastOneExists(matcher, TIMEOUT)
    private fun waitUntilGone(matcher: SemanticsMatcher) = compose.waitUntilDoesNotExist(matcher, TIMEOUT)

    private companion object {
        // La primera prueba carga Android entero, y eso puede tardar en una computadora ocupada.
        const val TIMEOUT = 20_000L
        const val HINT = "¡Toca el sushi!"
    }
}
