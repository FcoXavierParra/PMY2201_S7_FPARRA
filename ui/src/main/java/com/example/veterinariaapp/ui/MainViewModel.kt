package com.example.veterinariaapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaapp.datos.ContenedorCompartido
import com.example.veterinariaapp.servicio.ServicioClientes
import com.example.veterinariaapp.servicio.ServicioPedidos
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ViewModel de la pantalla de inicio y del menú: sección activa, resumen y progreso de carga.
// No conoce vistas ni Context: recibe sus servicios y publica estados con LiveData.
class MainViewModel(
    private val clientes: ServicioClientes = ContenedorCompartido.instancia.clientes,
    private val pedidos: ServicioPedidos = ContenedorCompartido.instancia.pedidos
) : ViewModel() {

    private val _seccion = MutableLiveData(Seccion.INICIO)
    val seccion: LiveData<Seccion> = _seccion

    private val _resumen = MutableLiveData(construirResumen())
    val resumen: LiveData<ResumenUi> = _resumen

    // Progreso: empieza en true para mostrar el indicador al abrir la app
    private val _cargando = MutableLiveData(true)
    val cargando: LiveData<Boolean> = _cargando

    private val _textoCarga = MutableLiveData("Cargando datos...")
    val textoCarga: LiveData<String> = _textoCarga

    init {
        refrescar("Cargando datos...")
    }

    // Cambiar de sección vuelve a leer el resumen, para que refleje los pedidos recién hechos
    fun irA(nueva: Seccion) {
        _seccion.value = nueva
        _resumen.value = construirResumen()
    }

    // Botón "Actualizar resumen": muestra progreso. La demora es simulada (ver README, 5.2)
    fun refrescar(texto: String = "Generando resumen...") {
        viewModelScope.launch {
            _textoCarga.value = texto
            _cargando.value = true
            delay(DEMORA_CARGA_MS)
            _resumen.value = construirResumen()
            _cargando.value = false
        }
    }

    private fun construirResumen() = ResumenUi(
        clientes = clientes.clientes().size,
        pedidos = pedidos.pedidos().size,
        ultimoCliente = clientes.ultimoClienteNuevo()?.nombre ?: "—"
    )

    companion object {
        const val DEMORA_CARGA_MS = 1200L
    }
}
