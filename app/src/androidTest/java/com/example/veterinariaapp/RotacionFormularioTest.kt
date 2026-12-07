package com.example.veterinariaapp

import android.content.pm.ActivityInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import org.junit.After
import org.junit.Rule
import org.junit.Test

// Prueba de integración: el formulario de pedido conserva sus datos al girar el dispositivo.
// Los datos viven en RegistroViewModel (sobrevive al cambio de configuración), no en la vista.
// Se ejecuta con: gradlew connectedDebugAndroidTest --no-configuration-cache
class RotacionFormularioTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @After
    fun volverAVertical() {
        composeRule.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    @Test
    fun datosYCantidadesSeConservanAlGirarLaPantalla() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Actualizar resumen").fetchSemanticsNodes().isNotEmpty()
        }
        abrirSeccion("Pedidos")

        composeRule.onNodeWithText("Nombre del dueño").performTextInput("Ana Soto")
        composeRule.onAllNodesWithText("+")[0].performClick()
        // La fila de cantidades está debajo de los campos y la LazyColumn no compone lo que no se ve: hay que desplazarla
        composeRule.onNode(hasScrollAction()).performScrollToIndex(1)
        composeRule.onNodeWithText("1").assertIsDisplayed()

        // Girar a horizontal: la actividad se recrea
        composeRule.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        composeRule.waitForIdle()

        // Compose restaura la posición de la lista (desplazada): volvemos al inicio para ver el campo de nombre
        composeRule.onNode(hasScrollAction()).performScrollToIndex(0)
        composeRule.onNodeWithText("Ana Soto").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToIndex(1)
        composeRule.onNodeWithText("1").assertIsDisplayed()
    }

    private fun abrirSeccion(nombre: String) {
        composeRule.onNodeWithContentDescription("Abrir menú").performClick()
        composeRule.onNodeWithText(nombre).performClick()
    }
}
