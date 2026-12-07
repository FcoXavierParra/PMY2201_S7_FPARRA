package com.example.veterinariaapp.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.ui.EstadoRegistro
import com.example.veterinariaapp.ui.componentes.FilaPedido
import com.example.veterinariaapp.ui.componentes.Titulo
import kotlinx.coroutines.launch

// Sección Pedidos: formulario de datos del dueño, cantidades por producto, confirmación y pedidos despachados
@Composable
fun PedidosSection(
    registro: EstadoRegistro,
    onNombre: (String) -> Unit,
    onCorreo: (String) -> Unit,
    onTelefono: (String) -> Unit,
    onDireccion: (String) -> Unit,
    onCantidad: (String, Int) -> Unit,
    onConfirmar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formulario = registro.formulario
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // Al enfocar un campo, la lista vuelve al formulario (primer ítem) para que se vea sobre el teclado
    val alEnfocar = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) scope.launch { listState.animateScrollToItem(0) } }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Titulo("Nuevo pedido")
                OutlinedTextField(value = formulario.nombre, onValueChange = onNombre, label = { Text("Nombre del dueño") }, modifier = alEnfocar, singleLine = true)
                OutlinedTextField(value = formulario.correo, onValueChange = onCorreo, label = { Text("Correo") }, modifier = alEnfocar, singleLine = true, isError = formulario.errorCorreo)
                OutlinedTextField(value = formulario.telefono, onValueChange = onTelefono, label = { Text("Teléfono") }, modifier = alEnfocar, singleLine = true, isError = formulario.errorTelefono)
                OutlinedTextField(value = formulario.direccion, onValueChange = onDireccion, label = { Text("Dirección") }, modifier = alEnfocar, singleLine = true)
            }
        }

        items(registro.filas, key = { it.nombre }) { fila ->
            FilaPedido(fila = fila, onCantidad = { nueva -> onCantidad(fila.nombre, nueva) })
        }

        item {
            Column {
                Button(onClick = onConfirmar, enabled = registro.puedeConfirmar, modifier = Modifier.fillMaxWidth()) {
                    Text("Confirmar pedido")
                }
                registro.mensaje?.let { Text(it, modifier = Modifier.padding(top = 8.dp)) }
            }
        }

        item { Titulo("Pedidos despachados (${registro.pedidosDespachados.size})") }
        items(registro.pedidosDespachados) { linea -> Text(linea) }
    }
}
