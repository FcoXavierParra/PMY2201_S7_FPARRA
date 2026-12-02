package com.example.veterinariaapp.servicio

import com.example.veterinariaapp.modelo.Cliente
import com.example.veterinariaapp.modelo.EstadoPedido
import com.example.veterinariaapp.modelo.Pedido
import com.example.veterinariaapp.modelo.Producto
import com.example.veterinariaapp.repositorio.ProductoRepositorio
import com.example.veterinariaapp.repositorio.Repositorio
import java.time.LocalDate

// Reglas de pedidos y stock (SRP: no sabe de mascotas ni consultas).
// Usa ServicioClientes para registrar o reutilizar al dueño de cada pedido.
class ServicioPedidos(
    private val repoProductos: ProductoRepositorio,
    private val repoPedidos: Repositorio<Pedido>,
    private val clientes: ServicioClientes
) {
    fun catalogo(): List<Producto> = repoProductos.catalogo()

    fun stock(producto: Producto): Int = repoProductos.stock(producto)

    // Solo pedidos DESPACHADOS (supuesto V4)
    fun pedidos(): List<Pedido> = repoPedidos.todos()

    // Productos pedidos que no alcanzan en stock. Lista vacía = el pedido se puede despachar
    fun faltantes(productos: List<Producto>): List<Faltante> =
        productos.groupingBy { it }.eachCount().mapNotNull { (producto, solicitados) ->
            val disponibles = stock(producto)
            if (disponibles < solicitados) Faltante(producto, solicitados, disponibles) else null
        }

    // Todo o nada: si hay stock de todo, descuenta, despacha y guarda el pedido.
    // Si falta algo, nada cambia en stock ni en pedidos: el resultado informa qué falta.
    fun confirmarPedido(
        cliente: Cliente,
        productos: List<Producto>,
        fecha: LocalDate,
        notas: String? = null
    ): ResultadoPedido {
        val registro = clientes.registrarCliente(cliente)
        val faltantes = faltantes(productos)
        val pedido = Pedido(registro.cliente, productos, fecha, notas)
        if (faltantes.isEmpty()) {
            productos.forEach { repoProductos.descontar(it) }
            pedido.despachar()
            repoPedidos.agregar(pedido)
        }
        return ResultadoPedido(pedido, faltantes, registro)
    }

    // Pedido ya realizado antes de iniciar la jornada: se guarda como despachado sin tocar el stock,
    // porque el stock inicial ya refleja su consumo
    fun registrarPedidoPrevio(pedido: Pedido) {
        clientes.registrarCliente(pedido.cliente)
        pedido.despachar()
        repoPedidos.agregar(pedido)
    }
}

data class Faltante(val producto: Producto, val solicitados: Int, val disponibles: Int)

// Lo que la pantalla necesita después de confirmar un pedido
data class ResultadoPedido(
    val pedido: Pedido,
    val faltantes: List<Faltante>,
    val registro: ResultadoRegistro
) {
    val despachado: Boolean
        get() = pedido.estado == EstadoPedido.DESPACHADO
}
