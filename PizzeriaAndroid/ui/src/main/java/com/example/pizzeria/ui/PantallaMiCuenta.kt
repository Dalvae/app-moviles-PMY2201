package com.example.pizzeria.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Actividad
import com.example.pizzeria.datos.EstadoPedido
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.Producto
import com.example.pizzeria.datos.hora
import com.example.pizzeria.utilidades.pesos

// lo que ve el cliente: sus pedidos en curso, su historial, promociones y los avisos que le llegaron
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMiCuenta(
    nombre: String,
    pedidos: List<Pedido>,
    promociones: List<Producto>,
    avisos: List<Actividad>,
    cargando: String?,
    alCerrarSesion: () -> Unit
) {
    var pestana by rememberSaveable { mutableIntStateOf(0) }
    val enCurso = pedidos.filter { it.enCurso }.sortedByDescending { it.id }
    val historial = pedidos.filter { !it.enCurso }.sortedByDescending { it.id }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Mis pedidos")
                        Text("Hola, $nombre", style = MaterialTheme.typography.labelMedium)
                    }
                },
                actions = {
                    IconButton(onClick = alCerrarSesion) { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesion") }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = pestana) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 }, text = { Text("En curso (${enCurso.size})") })
                Tab(selected = pestana == 1, onClick = { pestana = 1 }, text = { Text("Historial") })
                Tab(selected = pestana == 2, onClick = { pestana = 2 }, text = { Text("Avisos (${avisos.size})") })
            }
            cargando?.let {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (pestana) {
                        0 -> {
                            if (promociones.isNotEmpty()) item { TarjetaPromociones(promociones) }
                            if (enCurso.isEmpty() && cargando == null) item { Text("No tienes pedidos en curso") }
                            items(enCurso, key = { it.id }) { TarjetaSeguimiento(it, Modifier.animateItem()) }
                        }
                        1 -> {
                            if (historial.isEmpty()) item { Text("Todavia no tienes pedidos anteriores") }
                            item { Text("Llevas ${historial.count { it.estado == EstadoPedido.ENTREGADO }} pedidos entregados", fontWeight = FontWeight.Bold) }
                            items(historial, key = { it.id }) { pedido ->
                                OutlinedCard(modifier = Modifier.fillMaxWidth().animateItem()) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Pedido #${pedido.id}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            EtiquetaEstado(pedido.estado)
                                        }
                                        DetallePedido(pedido)
                                    }
                                }
                            }
                        }
                        else -> {
                            if (avisos.isEmpty()) item { Text("Todavia no te llegan avisos") }
                            items(avisos, key = { it.id }) { aviso ->
                                OutlinedCard(modifier = Modifier.fillMaxWidth().animateItem()) {
                                    FilaActividad(aviso, Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaPromociones(promociones: List<Producto>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Promociones de hoy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            for (producto in promociones) {
                Text("${producto.nombre}: -${producto.descuento}% (${pesos(producto.precio - producto.precio * producto.descuento / 100)})")
            }
        }
    }
}

// barra de avance: preparacion -> en camino -> entregado
@Composable
fun TarjetaSeguimiento(pedido: Pedido, modifier: Modifier = Modifier) {
    val avance = when (pedido.estado) {
        EstadoPedido.PREPARANDO -> 0.2f
        EstadoPedido.EN_CAMINO -> 0.65f
        else -> 1f
    }
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                EtiquetaEstado(pedido.estado)
            }
            LinearProgressIndicator(progress = { avance }, modifier = Modifier.fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Preparacion", style = MaterialTheme.typography.labelSmall)
                Text("En camino", style = MaterialTheme.typography.labelSmall)
                Text("Entregado", style = MaterialTheme.typography.labelSmall)
            }
            AnimatedVisibility(
                visible = pedido.estado == EstadoPedido.EN_CAMINO,
                enter = fadeIn(tween(DURACION_ENTRADA)),
                exit = fadeOut(tween(DURACION_SALIDA))
            ) {
                Text("${pedido.repartidor} va en camino, llega cerca de las ${hora(pedido.llegaA)}", fontWeight = FontWeight.Bold)
            }
            DetallePedido(pedido)
        }
    }
}
