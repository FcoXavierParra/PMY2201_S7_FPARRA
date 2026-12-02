package com.example.veterinariaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.veterinariaapp.datos.ContenedorCompartido
import com.example.veterinariaapp.modelo.Cliente
import com.example.veterinariaapp.modelo.Mascota
import com.example.veterinariaapp.modelo.Producto
import com.example.veterinariaapp.servicio.ServicioClientes
import com.example.veterinariaapp.servicio.ServicioPedidos
import com.example.veterinariaapp.utils.Resultado
import com.example.veterinariaapp.utils.formatearNombre
import com.example.veterinariaapp.utils.formatearPesos
import com.example.veterinariaapp.utils.formatearTelefono
import com.example.veterinariaapp.utils.validarCorreo
import java.time.LocalDate

// ViewModel de los formularios de registro: pedidos (formulario y confirmación), dueños, mascotas y consultas.
// El formulario vive aquí, no en la vista: así no se pierde al girar la pantalla ni al cambiar de sección.
class RegistroViewModel(
    private val clientes: ServicioClientes = ContenedorCompartido.instancia.clientes,
    private val pedidos: ServicioPedidos = ContenedorCompartido.instancia.pedidos
) : ViewModel() {

    private var formulario = FormularioPedido(cantidades = pedidos.catalogo().associate { it.nombre to 0 })
    private var mensaje: String? = null

    private val _estado = MutableLiveData(construir())
    val estado: LiveData<EstadoRegistro> = _estado

    // --- Formulario de pedido ---

    fun cambiarNombre(valor: String) {
        formulario = formulario.copy(nombre = valor)
        publicar()
    }

    fun cambiarCorreo(valor: String) {
        formulario = formulario.copy(correo = valor)
        publicar()
    }

    fun cambiarTelefono(valor: String) {
        formulario = formulario.copy(telefono = valor)
        publicar()
    }

    fun cambiarDireccion(valor: String) {
        formulario = formulario.copy(direccion = valor)
        publicar()
    }

    // El tope (stock y 10 unidades) se aplica en el formulario, no en la vista
    fun cambiarCantidad(producto: String, nueva: Int) {
        formulario = formulario.conCantidad(producto, nueva, stockDe(producto))
        publicar()
    }

    fun confirmarPedido() {
        val nombreOk = formatearNombre(formulario.nombre)
        val correoOk = validarCorreo(formulario.correo)
        val telefonoOk = formatearTelefono(formulario.telefono)
        val direccionOk = formulario.direccion.trim().ifEmpty { null }
        mensaje = when {
            nombreOk == null || correoOk == null || telefonoOk == null || direccionOk == null ->
                "Revisa nombre, correo, teléfono y dirección"
            !formulario.hayProductos -> "Agrega al menos un producto"
            else -> {
                val productos = formulario.cantidades.flatMap { (nombre, n) -> List(n) { productoPorNombre(nombre) } }
                val cliente = Cliente(nombreOk, telefonoOk, correoOk, direccionOk)
                val resultado = pedidos.confirmarPedido(cliente, productos, LocalDate.now())
                if (resultado.despachado) {
                    "Pedido #${resultado.pedido.id} despachado para ${resultado.registro.cliente.nombre}"
                } else {
                    "No se despachó. Falta stock de: " + resultado.faltantes.joinToString { f ->
                        "${f.producto.nombre} (pidió ${f.solicitados}, hay ${f.disponibles})"
                    }
                }
            }
        }
        publicar()
    }

    // --- Dueños, mascotas y consultas ---

    fun registrarConsulta(mascota: Mascota) {
        mensaje = when (val r = clientes.registrarConsulta(mascota, LocalDate.now(), MOTIVO_CONTROL)) {
            is Resultado.Exito -> "Consulta registrada para ${mascota.nombre}"
            is Resultado.Error -> r.mensaje
        }
        publicar()
    }

    // Se llama al entrar a la sección, porque otras secciones pudieron cambiar los datos (p. ej. stock)
    fun actualizar() = publicar()

    private fun publicar() {
        _estado.value = construir()
    }

    private fun productoPorNombre(nombre: String): Producto =
        pedidos.catalogo().first { it.nombre == nombre }

    private fun stockDe(nombre: String): Int = pedidos.stock(productoPorNombre(nombre))

    private fun construir() = EstadoRegistro(
        formulario = formulario,
        filas = pedidos.catalogo().map { producto ->
            val cantidad = formulario.cantidadDe(producto.nombre)
            val stock = pedidos.stock(producto)
            FilaPedidoUi(
                nombre = producto.nombre,
                detalle = "${formatearPesos(producto.precio)} · stock $stock",
                cantidad = cantidad,
                puedeRestar = cantidad > 0,
                puedeSumar = cantidad < minOf(FormularioPedido.MAX_UNIDADES, stock)
            )
        },
        puedeConfirmar = formulario.puedeConfirmar,
        duenos = clientes.clientes().map { "${it.nombre} · ${it.correo} · ${it.telefono}" },
        mascotas = clientes.mascotas().map { MascotaUi("${it.nombre} (${it.especie}) · dueño: ${it.dueno.nombre}", it) },
        consultas = clientes.consultas().map { it.toString() },
        pedidosDespachados = pedidos.pedidos().map {
            "#${it.id} · ${it.cliente.nombre} · ${it.fecha} · ${formatearPesos(it.calcularTotal().total)}"
        },
        mensaje = mensaje
    )

    companion object {
        // Motivo que usa el botón rápido "Registrar consulta" de la sección Dueños y mascotas
        const val MOTIVO_CONTROL = "Control de rutina"
    }
}
