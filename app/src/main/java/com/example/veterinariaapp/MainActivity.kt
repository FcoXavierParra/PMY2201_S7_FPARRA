package com.example.veterinariaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.veterinariaapp.ui.ConsultaViewModel
import com.example.veterinariaapp.ui.MainViewModel
import com.example.veterinariaapp.ui.RegistroViewModel
import com.example.veterinariaapp.ui.Seccion
import com.example.veterinariaapp.ui.componentes.Greeting
import com.example.veterinariaapp.ui.pantallas.PantallaVeterinaria
import com.example.veterinariaapp.ui.theme.VeterinariaTheme

// Punto de entrada: observa los tres ViewModels y reenvía las acciones. No contiene lógica de negocio ni de diseño.
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val registroViewModel: RegistroViewModel by viewModels()
    private val consultaViewModel: ConsultaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VeterinariaTheme {
                val seccion = mainViewModel.seccion.observeAsState(Seccion.INICIO).value
                val resumen = mainViewModel.resumen.observeAsState().value
                val cargando = mainViewModel.cargando.observeAsState(true).value
                val textoCarga = mainViewModel.textoCarga.observeAsState("Cargando datos...").value
                val errorCarga = mainViewModel.error.observeAsState().value
                val registro = registroViewModel.estado.observeAsState().value
                val productos = consultaViewModel.lista.observeAsState(emptyList()).value

                if (resumen == null || registro == null) {
                    // Sin datos todavía: se muestra un indicador en lugar de una pantalla vacía
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    PantallaVeterinaria(
                        encabezado = { Greeting() },
                        seccion = seccion,
                        onSeleccionar = { nueva ->
                            // Al cambiar de sección, cada ViewModel vuelve a leer sus datos (un pedido pudo cambiar el stock)
                            mainViewModel.irA(nueva)
                            registroViewModel.actualizar()
                            consultaViewModel.actualizar()
                        },
                        cargando = cargando,
                        textoCarga = textoCarga,
                        resumen = resumen,
                        onActualizar = { mainViewModel.refrescar() },
                        errorCarga = errorCarga,
                        registro = registro,
                        onNombre = registroViewModel::cambiarNombre,
                        onCorreo = registroViewModel::cambiarCorreo,
                        onTelefono = registroViewModel::cambiarTelefono,
                        onDireccion = registroViewModel::cambiarDireccion,
                        onCantidad = registroViewModel::cambiarCantidad,
                        onConfirmar = registroViewModel::confirmarPedido,
                        onRegistrarConsulta = registroViewModel::registrarConsulta,
                        productos = productos,
                        modifier = Modifier
                    )
                }
            }
        }
    }
}
