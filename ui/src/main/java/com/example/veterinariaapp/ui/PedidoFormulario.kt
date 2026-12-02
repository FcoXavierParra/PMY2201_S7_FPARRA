package com.example.veterinariaapp.ui

import com.example.veterinariaapp.utils.formatearTelefono
import com.example.veterinariaapp.utils.validarCorreo

// Estado del formulario de pedido. No depende de Android: sus reglas de presentación se prueban en la JVM.
// Las reglas de negocio (stock, despacho) no están aquí; están en ServicioPedidos.
data class FormularioPedido(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val direccion: String = "",
    // Unidades pedidas por producto (clave: nombre del producto)
    val cantidades: Map<String, Int> = emptyMap()
) {
    // Error visible solo si hay algo escrito y no es válido (un campo vacío aún no es un error)
    val errorCorreo: Boolean get() = correo.isNotBlank() && validarCorreo(correo) == null
    val errorTelefono: Boolean get() = telefono.isNotBlank() && formatearTelefono(telefono) == null

    val datosCompletos: Boolean
        get() = nombre.isNotBlank() && validarCorreo(correo) != null &&
            formatearTelefono(telefono) != null && direccion.isNotBlank()

    val hayProductos: Boolean get() = cantidades.values.sum() > 0

    val puedeConfirmar: Boolean get() = datosCompletos && hayProductos

    fun cantidadDe(producto: String): Int = cantidades[producto] ?: 0

    // Tope por producto: no más que el stock disponible y no más de MAX_UNIDADES por pedido
    fun conCantidad(producto: String, nueva: Int, stock: Int): FormularioPedido =
        copy(cantidades = cantidades + (producto to nueva.coerceIn(0, minOf(MAX_UNIDADES, stock))))

    companion object {
        const val MAX_UNIDADES = 10
    }
}
