package com.example.veterinariaapp

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextClearance
import org.junit.Rule
import org.junit.Test

// Prueba de integración de validaciones del formulario de pedido (vista → RegistroViewModel → FormularioPedido).
// El botón "Confirmar pedido" solo se habilita con datos válidos y al menos un producto.
// Se ejecuta con: gradlew connectedDebugAndroidTest --no-configuration-cache
class FormularioValidacionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun correoInvalidoDeshabilitaConfirmarHastaCorregirlo() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Actualizar resumen").fetchSemanticsNodes().isNotEmpty()
        }
        abrirSeccion("Pedidos")

        composeRule.onNodeWithText("Nombre del dueño").performTextInput("Ana Soto")
        composeRule.onNodeWithText("Correo").performTextInput("correo-sin-arroba")
        composeRule.onNodeWithText("Teléfono").performTextInput("912345678")
        composeRule.onNodeWithText("Dirección").performTextInput("Calle 1")
        // Hay producto elegido, pero el correo no es válido: no se puede confirmar
        composeRule.onAllNodesWithText("+")[0].performClick()
        composeRule.onNodeWithText("Confirmar pedido").assertIsNotEnabled()

        // Corregir el correo habilita el botón
        composeRule.onNodeWithText("correo-sin-arroba").performTextClearance()
        composeRule.onNodeWithText("Correo").performTextInput("ana@mail.com")
        composeRule.onNodeWithText("Confirmar pedido").assertIsEnabled()
    }

    private fun abrirSeccion(nombre: String) {
        composeRule.onNodeWithContentDescription("Abrir menú").performClick()
        composeRule.onNodeWithText(nombre).performClick()
    }
}
