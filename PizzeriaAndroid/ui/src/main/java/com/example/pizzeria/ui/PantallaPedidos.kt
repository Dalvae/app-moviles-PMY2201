package com.example.pizzeria.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Actividad
import com.example.pizzeria.datos.EstadoPedido
import com.example.pizzeria.datos.OrdenPedidos
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.Repartidor
import com.example.pizzeria.datos.contarPorEstado
import com.example.pizzeria.datos.filtrarActividades
import com.example.pizzeria.datos.filtrarPedidos
import com.example.pizzeria.datos.hora
import com.example.pizzeria.utilidades.pesos
import java.time.format.DateTimeFormatter

@Composable
fun PantallaPedidos(
    pedidos: List<Pedido>,
    repartidores: List<Repartidor>,
    actividades: List<Actividad>,
    guardando: String?,
    mensaje: String?,
    avisoEnlace: String?,
    alNuevoPedido: () -> Unit,
    alCambiarEstado: (Pedido, EstadoPedido) -> Unit,
    alAsignar: (Pedido, String) -> Unit,
    alEditar: (Pedido) -> Unit,
    alEliminar: (Pedido) -> Unit,
    alCompartir: (Pedido) -> Unit,
    alExportar: () -> Unit,
    alMostrarMensaje: () -> Unit,
    alVolver: () -> Unit
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var filtroEstado by rememberSaveable { mutableStateOf<EstadoPedido?>(null) }
    var orden by rememberSaveable { mutableStateOf(OrdenPedidos.RECIENTES) }
    var porEliminar by remember { mutableStateOf<Pedido?>(null) }
    var historialDe by remember { mutableStateOf<Pedido?>(null) }
    val visibles = remember(pedidos, busqueda, filtroEstado, orden) { filtrarPedidos(pedidos, busqueda, filtroEstado, orden) }
    val porEstado = remember(pedidos) { contarPorEstado(pedidos) }
    val snackbar = recordarSnackbar(mensaje, alMostrarMensaje)

    Scaffold(
        topBar = {
            BarraFormulario("Pedidos", alVolver) {
                TextButton(onClick = alExportar) { Text("Exportar", color = MaterialTheme.colorScheme.onPrimary) }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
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
                item { CampoBusqueda(busqueda, "Buscar por #, cliente, direccion o repartidor") { busqueda = it } }
                item {
                    FiltroChips(EstadoPedido.entries, filtroEstado, { "${it.texto} (${porEstado[it] ?: 0})" }) { filtroEstado = it }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuOrden(OrdenPedidos.entries, orden, { it.texto }) { orden = it }
                        Text("${visibles.size} de ${pedidos.size}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                guardando?.let { texto ->
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text(texto, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (visibles.isEmpty()) {
                    item {
                        Text(
                            if (pedidos.isEmpty()) "Todavia no hay pedidos" else "Ningun pedido coincide con el filtro",
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                items(visibles, key = { it.id }) { pedido ->
                    TarjetaPedido(
                        pedido = pedido,
                        repartidores = repartidores,
                        activo = guardando == null,
                        alCambiarEstado = { alCambiarEstado(pedido, it) },
                        alAsignar = { alAsignar(pedido, it) },
                        alEditar = { alEditar(pedido) },
                        alEliminar = { porEliminar = pedido },
                        alHistorial = { historialDe = pedido },
                        alCompartir = { alCompartir(pedido) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    porEliminar?.let { pedido ->
        DialogoConfirmar(
            titulo = "Eliminar pedido #${pedido.id}",
            texto = "Se eliminara el pedido de ${pedido.cliente.nombre} por ${pesos(pedido.total)}. Queda anotado en el registro.",
            textoConfirmar = "Eliminar",
            alConfirmar = {
                porEliminar = null
                alEliminar(pedido)
            },
            alCancelar = { porEliminar = null }
        )
    }

    historialDe?.let { pedido ->
        DialogoHistorial(pedido, filtrarActividades(actividades, "", null, pedido.id)) { historialDe = null }
    }
}

@Composable
fun TarjetaPedido(
    pedido: Pedido,
    repartidores: List<Repartidor>,
    activo: Boolean,
    alCambiarEstado: (EstadoPedido) -> Unit,
    alAsignar: (String) -> Unit,
    alEditar: () -> Unit,
    alEliminar: () -> Unit,
    alHistorial: () -> Unit,
    alCompartir: () -> Unit,
    modifier: Modifier = Modifier
) {
    var elegirRepartidor by remember { mutableStateOf(false) }

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("#${pedido.id} ${pedido.cliente.nombre}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                EtiquetaEstado(pedido.estado)
            }
            DetallePedido(pedido)
            Text("Repartidor: ${pedido.repartidor ?: "sin asignar"}", style = MaterialTheme.typography.bodyMedium)
            if (pedido.estado == EstadoPedido.EN_CAMINO) {
                Text("Llega cerca de las ${hora(pedido.llegaA)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                when (pedido.estado) {
                    EstadoPedido.PREPARANDO -> {
                        Button(onClick = { alCambiarEstado(EstadoPedido.EN_CAMINO) }, enabled = activo) { Text("Despachar") }
                        OutlinedButton(onClick = { alCambiarEstado(EstadoPedido.CANCELADO) }, enabled = activo) { Text("Cancelar") }
                    }
                    EstadoPedido.EN_CAMINO -> {
                        Button(onClick = { alCambiarEstado(EstadoPedido.ENTREGADO) }, enabled = activo) { Text("Marcar entregado") }
                    }
                    else -> {}
                }
                if (pedido.enCurso) {
                    Box {
                        OutlinedButton(onClick = { elegirRepartidor = true }, enabled = activo) { Text("Repartidor") }
                        DropdownMenu(expanded = elegirRepartidor, onDismissRequest = { elegirRepartidor = false }) {
                            for (repartidor in repartidores) {
                                DropdownMenuItem(
                                    text = { Text("${repartidor.nombre} (${repartidor.vehiculo})") },
                                    onClick = {
                                        elegirRepartidor = false
                                        alAsignar(repartidor.nombre)
                                    }
                                )
                            }
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f))
                IconButton(onClick = alHistorial) { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Historial del pedido") }
                if (pedido.estado == EstadoPedido.PREPARANDO) {
                    IconButton(onClick = alEditar, enabled = activo) { Icon(Icons.Default.Edit, contentDescription = "Editar pedido") }
                }
                if (pedido.estado != EstadoPedido.EN_CAMINO) {
                    IconButton(onClick = alEliminar, enabled = activo) { Icon(Icons.Default.Delete, contentDescription = "Eliminar pedido") }
                }
                IconButton(onClick = alCompartir) { Icon(Icons.Default.Share, contentDescription = "Compartir pedido") }
            }
        }
    }
}

// tambien la usa la vista del cliente
@Composable
fun DetallePedido(pedido: Pedido) {
    Text(pedido.direccion, style = MaterialTheme.typography.bodyMedium)
    Text(
        "${pedido.tamano.texto}: " + pedido.cantidades().entries.joinToString { "${it.value} x ${it.key.nombre}" },
        style = MaterialTheme.typography.bodyMedium
    )
    val ingredientes = pedido.ingredientes()
    if (ingredientes.isNotEmpty()) {
        Text("Ingredientes: ${ingredientes.joinToString()}", style = MaterialTheme.typography.bodySmall)
    }
    Text("Entrega: ${pedido.entrega.texto}", style = MaterialTheme.typography.bodySmall)
    if (pedido.notas.isNotEmpty()) Text("Notas: ${pedido.notas}", style = MaterialTheme.typography.bodySmall)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${pedido.fecha}  Total con IVA", style = MaterialTheme.typography.bodyMedium)
        Text(pesos(pedido.total), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun DialogoHistorial(pedido: Pedido, registros: List<Actividad>, alCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text("Historial del pedido #${pedido.id}") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (registros.isEmpty()) item { Text("Sin movimientos desde que se abrio la app") }
                items(registros, key = { it.id }) { FilaActividad(it) }
            }
        },
        confirmButton = { TextButton(onClick = alCerrar) { Text("Cerrar") } }
    )
}

private val FORMATO_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss")

@Composable
fun FilaActividad(actividad: Actividad, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small) {
                Text(actividad.tipo.texto, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
            Text("${actividad.momento.format(FORMATO_HORA)}  ${actividad.usuario}", style = MaterialTheme.typography.labelMedium)
        }
        Text(actividad.descripcion, style = MaterialTheme.typography.bodyMedium)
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
