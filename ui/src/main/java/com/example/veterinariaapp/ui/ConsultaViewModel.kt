package com.example.veterinariaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.veterinariaapp.datos.ContenedorCompartido
import com.example.veterinariaapp.repositorio.ProductoRepositorio
import com.example.veterinariaapp.utils.formatearPesos

// ViewModel de la sección Productos: lista del catálogo con precio y stock.
// Solo consulta; no cambia el stock (eso lo hace un pedido confirmado).
class ConsultaViewModel(
    private val productos: ProductoRepositorio = ContenedorCompartido.instancia.productos
) : ViewModel() {

    private val _productos = MutableLiveData(construir())
    val lista: LiveData<List<ProductoUi>> = _productos

    // Se llama al entrar a la sección, porque un pedido pudo cambiar el stock
    fun actualizar() {
        _productos.value = construir()
    }

    private fun construir(): List<ProductoUi> = productos.catalogo().map { producto ->
        ProductoUi(
            nombre = producto.nombre,
            detalle = "${formatearPesos(producto.precio)} · ${producto.categoria.etiqueta} · stock ${productos.stock(producto)}"
        )
    }
}
