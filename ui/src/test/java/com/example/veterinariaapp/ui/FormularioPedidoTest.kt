package com.example.veterinariaapp.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FormularioPedidoTest {

    private val completo = FormularioPedido(
        nombre = "Ana Soto",
        correo = "ana@mail.com",
        telefono = "912345678",
        direccion = "Calle 1",
        cantidades = mapOf("Collar" to 1)
    )

    @Test
    fun `formulario vacio no puede confirmar y no muestra errores`() {
        val vacio = FormularioPedido()
        assertFalse(vacio.puedeConfirmar)
        assertFalse(vacio.errorCorreo)
        assertFalse(vacio.errorTelefono)
    }

    @Test
    fun `formulario completo con un producto puede confirmar`() {
        assertTrue(completo.puedeConfirmar)
    }

    @Test
    fun `sin productos no puede confirmar aunque los datos esten completos`() {
        assertFalse(completo.copy(cantidades = mapOf("Collar" to 0)).puedeConfirmar)
    }

    @Test
    fun `correo con formato invalido marca error solo si hay texto`() {
        assertTrue(completo.copy(correo = "ana@mail").errorCorreo)
        assertFalse(completo.copy(correo = "").errorCorreo)
        assertFalse(completo.copy(correo = "ana@mail").puedeConfirmar)
    }

    @Test
    fun `telefono invalido marca error y no permite confirmar`() {
        val malo = completo.copy(telefono = "12-ab")
        assertTrue(malo.errorTelefono)
        assertFalse(malo.puedeConfirmar)
    }

    @Test
    fun `direccion vacia impide confirmar`() {
        assertFalse(completo.copy(direccion = "   ").puedeConfirmar)
    }

    @Test
    fun `cantidad no supera el stock disponible`() {
        val f = FormularioPedido().conCantidad("Alimento", nueva = 5, stock = 2)
        assertEquals(2, f.cantidadDe("Alimento"))
    }

    @Test
    fun `cantidad no supera el tope de 10 unidades por pedido`() {
        val f = FormularioPedido().conCantidad("Consulta", nueva = 15, stock = 49)
        assertEquals(FormularioPedido.MAX_UNIDADES, f.cantidadDe("Consulta"))
    }

    @Test
    fun `cantidad nunca baja de cero`() {
        val f = FormularioPedido().conCantidad("Collar", nueva = -1, stock = 3)
        assertEquals(0, f.cantidadDe("Collar"))
    }

    @Test
    fun `producto sin stock no se puede sumar`() {
        val f = FormularioPedido().conCantidad("Collar", nueva = 1, stock = 0)
        assertEquals(0, f.cantidadDe("Collar"))
    }
}
