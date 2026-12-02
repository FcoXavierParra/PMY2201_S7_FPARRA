package com.example.veterinariaapp.repositorio

// Contrato común de acceso a datos: guardar y leer elementos en orden de registro.
// Los servicios dependen de esta interfaz, no de cómo se guardan (lista en memoria hoy; base de datos después).
interface Repositorio<T> {
    fun todos(): List<T>

    // Devuelve el elemento guardado que es igual al recibido, o null si no existe
    fun buscar(elemento: T): T?

    // false si ya existía uno igual: no se guarda dos veces
    fun agregar(elemento: T): Boolean
}

// Implementación en memoria: una lista local, como pide S7
class RepositorioEnMemoria<T> : Repositorio<T> {
    private val elementos = mutableListOf<T>()

    override fun todos(): List<T> = elementos.toList()

    override fun buscar(elemento: T): T? = elementos.find { it == elemento }

    override fun agregar(elemento: T): Boolean {
        if (buscar(elemento) != null) return false
        elementos += elemento
        return true
    }
}
