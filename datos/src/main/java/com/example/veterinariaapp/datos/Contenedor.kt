package com.example.veterinariaapp.datos

import com.example.veterinariaapp.modelo.Pedido
import com.example.veterinariaapp.repositorio.ProductoRepositorioMemoria
import com.example.veterinariaapp.repositorio.ProductoRepositorio
import com.example.veterinariaapp.repositorio.RepositorioEnMemoria
import com.example.veterinariaapp.servicio.ServicioClientes
import com.example.veterinariaapp.servicio.ServicioPedidos

// Composición de la aplicación (inyección manual). Crea cada repositorio y servicio una sola vez,
// los conecta por interfaz y carga la jornada inicial. Los ViewModels reciben de aquí sus dependencias.
class Contenedor(semilla: DatosIniciales = DatosIniciales()) {
    val productos: ProductoRepositorio = ProductoRepositorioMemoria(semilla.catalogo, semilla.stockInicial())

    val clientes = ServicioClientes(
        repoClientes = RepositorioEnMemoria(),
        repoMascotas = RepositorioEnMemoria(),
        repoConsultas = RepositorioEnMemoria()
    )

    val pedidos = ServicioPedidos(
        repoProductos = productos,
        repoPedidos = RepositorioEnMemoria<Pedido>(),
        clientes = clientes
    )

    init {
        // Pedidos previos a la jornada: se guardan como despachados sin tocar el stock (ya está descontado)
        pedidos.registrarPedidoPrevio(Pedido(semilla.juan, listOf(semilla.consulta, semilla.antiparasitario), semilla.fechaPedidosPrevios))
        pedidos.registrarPedidoPrevio(Pedido(semilla.juan, listOf(semilla.alimento), semilla.fechaPedidosPrevios))
        pedidos.registrarPedidoPrevio(Pedido(semilla.maria, listOf(semilla.vacuna), semilla.fechaPedidosPrevios))

        clientes.registrarMascota(semilla.firulais)
        clientes.registrarMascota(semilla.michi)
        clientes.registrarConsulta(semilla.firulais, semilla.fechaPedidosPrevios, "Control anual")
    }
}

// Instancia única para toda la app. Los ViewModels la usan como valor por defecto, así todos ven los mismos datos
object ContenedorCompartido {
    val instancia: Contenedor by lazy { Contenedor() }
}
