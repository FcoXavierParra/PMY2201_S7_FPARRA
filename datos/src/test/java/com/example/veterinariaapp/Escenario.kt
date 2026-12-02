package com.example.veterinariaapp

import com.example.veterinariaapp.datos.Contenedor
import com.example.veterinariaapp.datos.DatosIniciales

// Jornada inicial lista para cada prueba: la semilla (clientes, mascotas, stock) y el contenedor que la usa
class Escenario {
    val semilla = DatosIniciales()
    val contenedor = Contenedor(semilla)
}
