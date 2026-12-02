package com.example.veterinariaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.modelo.Mascota
import kotlinx.coroutines.launch

// Contenido de cada sección del menú. Son funciones sin lógica: reciben datos ya preparados y reportan acciones.

@Composable
fun InicioSection(
    encabezado: @Composable () -> Unit,
    resumen: ResumenUi,
    onActualizar: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { encabezado() }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Resumen", style = MaterialTheme.typography.titleMedium)
                    Text("Clientes registrados: ${resumen.clientes}")
                    Text("Pedidos realizados: ${resumen.pedidos}")
                    Text("Último cliente registrado: ${resumen.ultimoCliente}")
                }
            }
        }
        item {
            Button(onClick = onActualizar, modifier = Modifier.fillMaxWidth()) { Text("Actualizar resumen") }
        }
        item {
            Text(
                "Usa el menú (⋮) de la barra superior para ir a Dueños y mascotas, Productos o Pedidos.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun ClientesSection(
    registro: EstadoRegistro,
    onRegistrarConsulta: (Mascota) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Titulo("Dueños (${registro.duenos.size})") }
        items(registro.duenos) { linea -> Text(linea) }
        item { Titulo("Mascotas (${registro.mascotas.size})") }
        items(registro.mascotas) { mascota ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(mascota.texto, modifier = Modifier.padding(end = 8.dp))
                OutlinedButton(onClick = { onRegistrarConsulta(mascota.mascota) }) { Text("Registrar consulta") }
            }
        }
        item { Titulo("Consultas (${registro.consultas.size})") }
        items(registro.consultas) { linea -> Text(linea) }
        registro.mensaje?.let { mensaje -> item { Text(mensaje, modifier = Modifier.padding(top = 8.dp)) } }
    }
}

@Composable
fun ProductosSection(productos: List<ProductoUi>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Titulo("Productos y servicios (${productos.size})") }
        items(productos) { producto ->
            Column {
                Text(producto.nombre)
                Text(producto.detalle, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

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

@Composable
private fun Titulo(texto: String) {
    Column {
        Spacer(Modifier.height(8.dp))
        Text(texto, style = MaterialTheme.typography.titleMedium)
        HorizontalDivider()
    }
}

@Composable
private fun FilaPedido(fila: FilaPedidoUi, onCantidad: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.padding(end = 8.dp)) {
            Text(fila.nombre)
            Text(fila.detalle, style = MaterialTheme.typography.bodySmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { onCantidad(fila.cantidad - 1) }, enabled = fila.puedeRestar) { Text("−") }
            Text("${fila.cantidad}")
            TextButton(onClick = { onCantidad(fila.cantidad + 1) }, enabled = fila.puedeSumar) { Text("+") }
        }
    }
}
