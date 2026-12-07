package com.example.veterinariaapp

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

// Prueba de integración del indicador de progreso: MainViewModel publica cargando=true,
// PantallaVeterinaria muestra el panel de carga y lo oculta al terminar (con fade out).
// Se ejecuta con: gradlew connectedDebugAndroidTest --no-configuration-cache
class ProgresoCargaTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun actualizarResumenMuestraProgresoYLuegoElContenido() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Actualizar resumen").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Actualizar resumen").performClick()

        // Durante la demora (1,2 s) se ve el texto del progreso
        composeRule.onNodeWithText("Generando resumen...").assertIsDisplayed()

        // Al terminar, el progreso desaparece y vuelve el contenido de Inicio
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Generando resumen...").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithText("Actualizar resumen").assertIsDisplayed()
    }
}
