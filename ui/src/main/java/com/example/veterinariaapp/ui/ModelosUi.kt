package com.example.veterinariaapp.ui

import com.example.veterinariaapp.modelo.Mascota

// Lo que cada pantalla muestra, ya preparado por su ViewModel.
// Las vistas (Composables) solo leen estos datos y reportan acciones: no formatean ni calculan.

// Resumen de la pantalla de inicio
data class ResumenUi(
    val clientes: Int,
    val pedidos: Int,
    val ultimoCliente: String
)

// Una fila de la sección Productos
data class ProductoUi(
    val nombre: String,
    val detalle: String
)

// Una fila del formulario de pedido: producto, cantidad y si se puede sumar o restar
data class FilaPedidoUi(
    val nombre: String,
    val detalle: String,
    val cantidad: Int,
    val puedeRestar: Boolean,
    val puedeSumar: Boolean
)

// Una mascota de la lista, con el objeto necesario para registrar su consulta
data class MascotaUi(
    val texto: String,
    val mascota: Mascota
)

// Todo lo que muestran las secciones Dueños y mascotas y Pedidos (RegistroViewModel)
data class EstadoRegistro(
    val formulario: FormularioPedido,
    val filas: List<FilaPedidoUi>,
    val puedeConfirmar: Boolean,
    val duenos: List<String>,
    val mascotas: List<MascotaUi>,
    val consultas: List<String>,
    val pedidosDespachados: List<String>,
    val mensaje: String?
)
