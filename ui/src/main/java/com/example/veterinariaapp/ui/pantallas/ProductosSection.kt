package com.example.veterinariaapp.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.veterinariaapp.ui.ProductoUi
import com.example.veterinariaapp.ui.componentes.Titulo

// Sección Productos: catálogo con precio, categoría y stock (solo lectura)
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
