package com.example.veterinariaapp

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import org.junit.Rule
import org.junit.Test

// Prueba de interfaz (complementaria): abrir el menú, ir a Pedidos y ver el formulario.
// Se ejecuta en el emulador con: gradlew connectedDebugAndroidTest --no-configuration-cache
class NavegacionMenuTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun menuLlevaAPedidosYMuestraFormulario() {
        // La carga inicial dura 1,2 s: esperamos a que aparezca el contenido de Inicio
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Actualizar resumen").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithContentDescription("Abrir menú").performClick()
        composeRule.onNodeWithText("Pedidos").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Nuevo pedido").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Nuevo pedido").assertIsDisplayed()
    }
}
