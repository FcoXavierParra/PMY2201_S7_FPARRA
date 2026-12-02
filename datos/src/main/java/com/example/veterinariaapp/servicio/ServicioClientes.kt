package com.example.veterinariaapp.servicio

import com.example.veterinariaapp.modelo.Cliente
import com.example.veterinariaapp.modelo.Consulta
import com.example.veterinariaapp.modelo.Mascota
import com.example.veterinariaapp.repositorio.Repositorio
import com.example.veterinariaapp.utils.Resultado
import java.time.LocalDate

// Reglas de dueños, mascotas y consultas (SRP: no sabe de stock ni de pedidos).
// Recibe los repositorios por constructor: depende de interfaces, no de listas concretas.
class ServicioClientes(
    private val repoClientes: Repositorio<Cliente>,
    private val repoMascotas: Repositorio<Mascota>,
    private val repoConsultas: Repositorio<Consulta>
) {
    fun clientes(): List<Cliente> = repoClientes.todos()

    fun mascotas(): List<Mascota> = repoMascotas.todos()

    fun consultas(): List<Consulta> = repoConsultas.todos()

    // Último cliente NUEVO (supuesto V3). Los reutilizados no se agregan, así que no cambian el orden
    fun ultimoClienteNuevo(): Cliente? = repoClientes.todos().lastOrNull()

    // Si ya existe un cliente con el mismo nombre y correo, se reutiliza y se actualizan sus datos de contacto
    fun registrarCliente(cliente: Cliente): ResultadoRegistro {
        repoClientes.buscar(cliente)?.let { existente ->
            return ResultadoRegistro(existente, esNuevo = false, datosActualizados = existente.actualizarContacto(cliente))
        }
        repoClientes.agregar(cliente)
        return ResultadoRegistro(cliente, esNuevo = true)
    }

    fun registrarMascota(mascota: Mascota): Resultado<Mascota> {
        if (repoClientes.buscar(mascota.dueno) == null) {
            return Resultado.Error("El dueño ${mascota.dueno.nombre} no está registrado")
        }
        if (!repoMascotas.agregar(mascota)) {
            return Resultado.Error("${mascota.nombre} ya está registrada para ${mascota.dueno.nombre}")
        }
        return Resultado.Exito(mascota)
    }

    fun registrarConsulta(mascota: Mascota, fecha: LocalDate, motivo: String): Resultado<Consulta> {
        if (repoMascotas.buscar(mascota) == null) {
            return Resultado.Error("${mascota.nombre} no está registrada")
        }
        if (motivo.isBlank()) {
            return Resultado.Error("La consulta debe indicar el motivo")
        }
        val consulta = Consulta(mascota, fecha, motivo.trim())
        repoConsultas.agregar(consulta)
        return Resultado.Exito(consulta)
    }
}

// Lo que se informa después de registrar (o reutilizar) un cliente
data class ResultadoRegistro(
    val cliente: Cliente,
    val esNuevo: Boolean,
    // Campos de contacto del cliente existente que se reemplazaron por los nuevos
    val datosActualizados: List<String> = emptyList()
)
