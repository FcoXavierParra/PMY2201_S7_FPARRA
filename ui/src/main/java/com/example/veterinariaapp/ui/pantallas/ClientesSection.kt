package com.example.veterinariaapp.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.modelo.Mascota
import com.example.veterinariaapp.ui.EstadoRegistro
import com.example.veterinariaapp.ui.componentes.Titulo

// Sección Dueños y mascotas: lista de dueños, mascotas (con botón de consulta), consultas y mensaje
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
