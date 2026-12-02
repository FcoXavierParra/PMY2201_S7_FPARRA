package com.example.veterinariaapp

import com.example.veterinariaapp.modelo.EstadoPedido
import com.example.veterinariaapp.modelo.calcularTotales
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ServicioPedidosTest {

    private val hoy = LocalDate.of(2026, 11, 19)

    // --- Resumen de pedidos previos (supuesto V4: solo despachados) ---

    @Test
    fun `resumen inicial cuenta los pedidos previos despachados`() {
        assertEquals(3, Escenario().contenedor.pedidos.pedidos().size)
    }

    // --- Pedidos con stock (supuesto V4) ---

    @Test
    fun `pedido con stock se despacha, descuenta stock y cuenta como realizado`() {
        val e = Escenario()
        val p = e.contenedor.pedidos
        val resultado = p.confirmarPedido(e.semilla.juan, listOf(e.semilla.vacuna, e.semilla.vacuna), hoy)
        assertTrue(resultado.despachado)
        assertEquals(EstadoPedido.DESPACHADO, resultado.pedido.estado)
        assertEquals(9 - 2, p.stock(e.semilla.vacuna))
        assertEquals(4, p.pedidos().size)
    }

    @Test
    fun `pedido sin stock queda pendiente, informa faltante y no descuenta nada`() {
        val e = Escenario()
        val p = e.contenedor.pedidos
        val resultado = p.confirmarPedido(e.semilla.maria, listOf(e.semilla.collar), hoy)
        assertFalse(resultado.despachado)
        assertEquals(EstadoPedido.PENDIENTE, resultado.pedido.estado)
        assertEquals(1, resultado.faltantes.size)
        assertEquals(0, resultado.faltantes.first().disponibles)
        assertEquals(0, p.stock(e.semilla.collar))
        assertEquals(3, p.pedidos().size)
    }

    @Test
    fun `pedido que supera el stock disponible no se despacha ni descuenta a medias`() {
        val e = Escenario()
        // Hay 4 unidades de alimento: pedir 5 debe fallar, y la consulta de al lado tampoco debe descontarse
        val productos = List(5) { e.semilla.alimento } + e.semilla.consulta
        val resultado = e.contenedor.pedidos.confirmarPedido(e.semilla.juan, productos, hoy)
        assertFalse(resultado.despachado)
        assertEquals(5, resultado.faltantes.first().solicitados)
        assertEquals(4, e.contenedor.pedidos.stock(e.semilla.alimento))
        assertEquals(49, e.contenedor.pedidos.stock(e.semilla.consulta))
    }

    @Test
    fun `pedido despachado no se vuelve a procesar`() {
        val e = Escenario()
        val pedido = e.contenedor.pedidos.confirmarPedido(e.semilla.juan, listOf(e.semilla.vacuna), hoy).pedido
        assertFailsWithIllegalState { pedido.despachar() }
    }

    @Test
    fun `pedido de dueno nuevo registra al cliente aunque no haya stock`() {
        val e = Escenario()
        val nuevo = com.example.veterinariaapp.modelo.Cliente("Pedro Soto", "+56 (933) 111-222", "pedro@mail.com", "Calle Falsa 123")
        e.contenedor.pedidos.confirmarPedido(nuevo, listOf(e.semilla.collar), hoy)
        assertEquals(3, e.contenedor.clientes.clientes().size)
    }

    // --- Totales con IVA ---

    @Test
    fun `total suma IVA del 19 por ciento redondeado`() {
        val e = Escenario()
        val totales = calcularTotales(listOf(e.semilla.consulta))
        assertEquals(15990, totales.subtotal)
        assertEquals(3038, totales.iva)
        assertEquals(19028, totales.total)
    }

    private fun assertFailsWithIllegalState(bloque: () -> Unit) {
        try {
            bloque()
        } catch (e: IllegalStateException) {
            return
        }
        throw AssertionError("Se esperaba IllegalStateException")
    }
}
