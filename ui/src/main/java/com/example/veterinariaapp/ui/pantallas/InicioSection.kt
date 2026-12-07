package com.example.veterinariaapp.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.ui.ResumenUi

// Sección Inicio: encabezado, resumen de datos y botón para refrescar (con progreso en MainViewModel)
@Composable
fun InicioSection(
    encabezado: @Composable () -> Unit,
    resumen: ResumenUi,
    onActualizar: () -> Unit,
    errorCarga: String?,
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
            Column {
                Button(onClick = onActualizar, modifier = Modifier.fillMaxWidth()) { Text("Actualizar resumen") }
                errorCarga?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            }
        }
        item {
            Text(
                "Usa el menú (⋮) de la barra superior para ir a Dueños y mascotas, Productos o Pedidos.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
