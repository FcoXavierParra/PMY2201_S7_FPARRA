package com.example.veterinariaapp

import com.example.veterinariaapp.modelo.Cliente
import com.example.veterinariaapp.modelo.Mascota
import com.example.veterinariaapp.repositorio.RepositorioEnMemoria
import com.example.veterinariaapp.utils.Resultado
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ServicioClientesTest {

    private val hoy = LocalDate.of(2026, 11, 19)

    private fun nuevoCliente(nombre: String = "Pedro Soto", correo: String = "pedro@mail.com") =
        Cliente(nombre, "+56 (933) 111-222", correo, "Calle Falsa 123")

    // --- Resumen inicial (supuestos V2 y V3) ---

    @Test
    fun `resumen inicial cuenta clientes y ultimo cliente nuevo`() {
        val c = Escenario().contenedor.clientes
        assertEquals(2, c.clientes().size)
        assertEquals("María López", c.ultimoClienteNuevo()?.nombre)
    }

    // --- Clientes (V3) ---

    @Test
    fun `cliente nuevo suma al total y pasa a ser el ultimo`() {
        val c = Escenario().contenedor.clientes
        val resultado = c.registrarCliente(nuevoCliente())
        assertTrue(resultado.esNuevo)
        assertEquals(3, c.clientes().size)
        assertEquals("Pedro Soto", c.ultimoClienteNuevo()?.nombre)
    }

    @Test
    fun `cliente reutilizado no suma y no cambia el ultimo cliente`() {
        val c = Escenario().contenedor.clientes
        val resultado = c.registrarCliente(nuevoCliente("María López", "maria@mail.com"))
        assertFalse(resultado.esNuevo)
        assertEquals(2, c.clientes().size)
        assertEquals("María López", c.ultimoClienteNuevo()?.nombre)
    }

    @Test
    fun `cliente reutilizado actualiza telefono y direccion`() {
        val c = Escenario().contenedor.clientes
        val nuevo = Cliente("María López", "+56 (900) 000-111", "maria@mail.com", "Nueva dirección 9")
        val resultado = c.registrarCliente(nuevo)
        assertEquals(listOf("teléfono", "dirección"), resultado.datosActualizados)
    }

    @Test
    fun `cliente con mismo nombre y correo en mayusculas se reutiliza`() {
        val c = Escenario().contenedor.clientes
        val resultado = c.registrarCliente(nuevoCliente("MARÍA LÓPEZ", "MARIA@mail.com"))
        assertFalse(resultado.esNuevo)
        assertEquals(2, c.clientes().size)
    }

    // --- Mascotas y consultas ---

    @Test
    fun `mascota de dueno no registrado se rechaza`() {
        val c = Escenario().contenedor.clientes
        val mascota = Mascota("Rex", "Perro", nuevoCliente())
        assertIs<Resultado.Error>(c.registrarMascota(mascota))
    }

    @Test
    fun `mascota repetida se rechaza`() {
        val e = Escenario()
        assertIs<Resultado.Error>(e.contenedor.clientes.registrarMascota(e.semilla.firulais))
    }

    @Test
    fun `consulta de mascota registrada se guarda`() {
        val e = Escenario()
        val c = e.contenedor.clientes
        val antes = c.consultas().size
        val resultado = c.registrarConsulta(e.semilla.michi, hoy, "Vacunación")
        assertIs<Resultado.Exito<*>>(resultado)
        assertEquals(antes + 1, c.consultas().size)
    }

    @Test
    fun `consulta sin motivo o de mascota no registrada se rechaza`() {
        val e = Escenario()
        val c = e.contenedor.clientes
        assertIs<Resultado.Error>(c.registrarConsulta(e.semilla.michi, hoy, "  "))
        assertIs<Resultado.Error>(c.registrarConsulta(Mascota("Rex", "Perro", e.semilla.juan), hoy, "Control"))
    }

    // --- Repositorio en memoria (S7: lista local con interfaz) ---

    @Test
    fun `repositorio no guarda dos elementos iguales y conserva el orden de registro`() {
        val repo = RepositorioEnMemoria<Cliente>()
        assertTrue(repo.agregar(nuevoCliente("Ana", "ana@mail.com")))
        assertTrue(repo.agregar(nuevoCliente("Beto", "beto@mail.com")))
        assertFalse(repo.agregar(nuevoCliente("ANA", "ana@mail.com")))
        assertEquals(listOf("Ana", "Beto"), repo.todos().map { it.nombre })
    }
}
