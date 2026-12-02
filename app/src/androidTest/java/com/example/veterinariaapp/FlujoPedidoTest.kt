package com.example.veterinariaapp

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Prueba de integración vista → ViewModel → servicio → repositorio, en el emulador.
// Flujo: leer el stock de Consulta general, confirmar un pedido de una unidad y volver a leer el stock.
// Se compara con el valor anterior (no con un número fijo), porque el estado vive mientras dure el proceso de la app.
// Se ejecuta con: gradlew connectedDebugAndroidTest --no-configuration-cache
class FlujoPedidoTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun pedidoConfirmadoDescuentaElStockEnProductos() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Actualizar resumen").fetchSemanticsNodes().isNotEmpty()
        }

        abrirSeccion("Productos")
        val stockAntes = stockDeConsultaGeneral()

        abrirSeccion("Pedidos")
        composeRule.onNodeWithText("Nombre del dueño").performTextInput("Ana Soto")
        composeRule.onNodeWithText("Correo").performTextInput("ana@mail.com")
        composeRule.onNodeWithText("Teléfono").performTextInput("912345678")
        composeRule.onNodeWithText("Dirección").performTextInput("Calle 1")
        // La primera fila del formulario es Consulta general
        composeRule.onAllNodesWithText("+")[0].performClick()
        composeRule.onNodeWithText("Confirmar pedido").performClick()
        composeRule.onNodeWithText("Pedido #", substring = true).assertExists()

        abrirSeccion("Productos")
        assertEquals(stockAntes - 1, stockDeConsultaGeneral())
    }

    private fun abrirSeccion(nombre: String) {
        composeRule.onNodeWithContentDescription("Abrir menú").performClick()
        composeRule.onNodeWithText(nombre).performClick()
    }

    // La primera fila de la sección Productos es Consulta general; su detalle termina en "stock N"
    private fun stockDeConsultaGeneral(): Int {
        val texto = composeRule.onAllNodesWithText("stock ", substring = true)
            .fetchSemanticsNodes().first()
            .config[SemanticsProperties.Text]
            .joinToString("") { it.text }
        return texto.substringAfter("stock ").trim().toInt()
    }
}
