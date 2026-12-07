package com.example.veterinariaapp.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.ui.FilaPedidoUi

// Piezas gráficas reutilizadas por varias pantallas. Reciben datos ya preparados; no calculan nada.

// Encabezado de cada bloque de una lista: texto con una línea divisoria
@Composable
internal fun Titulo(texto: String) {
    Column {
        Spacer(Modifier.height(8.dp))
        Text(texto, style = MaterialTheme.typography.titleMedium)
        HorizontalDivider()
    }
}

// Fila del formulario de pedido: nombre, precio y stock, con botones para restar y sumar unidades
@Composable
internal fun FilaPedido(fila: FilaPedidoUi, onCantidad: (Int) -> Unit) {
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
