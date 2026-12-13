package com.example.pizzeria.ui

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.EstadoPedido
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.utilidades.pesos

@Composable
fun PantallaPedidos(
    pedidos: List<Pedido>,
    guardando: String?,
    avisoEnlace: String?,
    alNuevoPedido: () -> Unit,
    alDespachar: (Pedido) -> Unit,
    alCancelar: (Pedido) -> Unit,
    alCompartir: (Pedido) -> Unit,
    alExportar: () -> Unit,
    alVolver: () -> Unit
) {
    Scaffold(
        topBar = {
            BarraFormulario("Pedidos", alVolver) {
                TextButton(onClick = alExportar) { Text("Exportar", color = MaterialTheme.colorScheme.onPrimary) }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                avisoEnlace?.let { aviso ->
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Text(aviso, modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item { TituloSeccion("${pedidos.size} pedidos", "Nuevo pedido", alNuevoPedido, activo = guardando == null) }
                guardando?.let { mensaje ->
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text(mensaje, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (pedidos.isEmpty()) {
                    item {
                        Text("Todavia no hay pedidos", modifier = Modifier.fillMaxWidth().padding(8.dp), textAlign = TextAlign.Center)
                    }
                }
                // los mas nuevos arriba
                items(pedidos.asReversed(), key = { it.id }) { pedido ->
                    TarjetaPedido(
                        pedido = pedido,
                        activo = guardando == null,
                        alDespachar = { alDespachar(pedido) },
                        alCancelar = { alCancelar(pedido) },
                        alCompartir = { alCompartir(pedido) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaPedido(
    pedido: Pedido,
    activo: Boolean,
    alDespachar: () -> Unit,
    alCancelar: () -> Unit,
    alCompartir: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("#${pedido.id} ${pedido.cliente.nombre}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                EtiquetaEstado(pedido.estado)
            }
            Text("Repartidor: ${pedido.repartidor ?: "sin asignar"}", style = MaterialTheme.typography.bodyMedium)
            Text(pedido.direccion, style = MaterialTheme.typography.bodyMedium)
            Text(
                pedido.cantidades().entries.joinToString { "${it.value} x ${it.key.nombre}" },
                style = MaterialTheme.typography.bodySmall
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${pedido.fecha}  Total con IVA", style = MaterialTheme.typography.bodyMedium)
                Text(pesos(pedido.total), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (pedido.estado == EstadoPedido.PREPARANDO) {
                    Button(onClick = alDespachar, enabled = activo) { Text("Despachar") }
                    OutlinedButton(onClick = alCancelar, enabled = activo) { Text("Cancelar") }
                }
                Box(modifier = Modifier.weight(1f))
                IconButton(onClick = alCompartir) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir pedido")
                }
            }
        }
    }
}

@Composable
fun EtiquetaEstado(estado: EstadoPedido) {
    val color = when (estado) {
        EstadoPedido.PREPARANDO -> MaterialTheme.colorScheme.surfaceVariant
        EstadoPedido.EN_CAMINO -> Color(0xFFFFE08A)
        EstadoPedido.ENTREGADO -> Color(0xFFC8E6C9)
        EstadoPedido.CANCELADO -> MaterialTheme.colorScheme.primaryContainer
    }
    Surface(color = color, shape = MaterialTheme.shapes.small) {
        Text(estado.texto, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}
