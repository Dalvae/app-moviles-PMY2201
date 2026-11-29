package com.example.pizzeria.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Producto
import com.example.pizzeria.utilidades.pesos

@Composable
fun PantallaProductos(
    productos: List<Producto>,
    cargando: Boolean,
    alVolver: () -> Unit
) {
    Scaffold(topBar = { BarraFormulario("Productos", alVolver) }) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (cargando) {
                MensajeCarga("Cargando productos...", Modifier.align(Alignment.Center))
            }

            AnimatedVisibility(
                visible = !cargando && productos.isNotEmpty(),
                enter = fadeIn(animationSpec = tween(DURACION_ENTRADA))
            ) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(productos) { producto ->
                        TarjetaProducto(producto)
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaProducto(producto: Producto) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(producto.nombre, fontWeight = FontWeight.Bold)
                Text(producto.categoria.texto, style = MaterialTheme.typography.bodyMedium)
            }
            if (producto.enPromocion) {
                AssistChip(onClick = {}, label = { Text("-${producto.descuento}%") })
            }
            Text(
                pesos(producto.precio),
                modifier = Modifier.padding(start = 12.dp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
