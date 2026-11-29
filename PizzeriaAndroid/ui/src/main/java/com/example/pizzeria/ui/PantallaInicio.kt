package com.example.pizzeria.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.Resumen
import com.example.pizzeria.utilidades.pesos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    usuario: String?,
    clientes: List<Cliente>,
    pedidos: List<Pedido>,
    resumen: Resumen?,
    generandoResumen: Boolean,
    cargandoDatos: String?,
    alNuevoCliente: () -> Unit,
    alNuevoPedido: () -> Unit,
    alVerProductos: () -> Unit,
    alActualizarResumen: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Pizzeria")
                        usuario?.let { Text("Hola, $it", style = MaterialTheme.typography.labelMedium) }
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }
                        DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                            OpcionMenu("Nuevo cliente", Icons.Default.Person, activa = cargandoDatos == null) {
                                menuAbierto = false
                                alNuevoCliente()
                            }
                            OpcionMenu("Nuevo pedido", Icons.Default.ShoppingCart, activa = clientes.isNotEmpty() && cargandoDatos == null) {
                                menuAbierto = false
                                alNuevoPedido()
                            }
                            OpcionMenu("Productos", Icons.AutoMirrored.Filled.List) {
                                menuAbierto = false
                                alVerProductos()
                            }
                            HorizontalDivider()
                            OpcionMenu("Actualizar resumen", Icons.Default.Refresh, activa = !generandoResumen) {
                                menuAbierto = false
                                alActualizarResumen()
                            }
                            HorizontalDivider()
                            OpcionMenu("Cerrar sesion", Icons.AutoMirrored.Filled.ExitToApp) {
                                menuAbierto = false
                                alCerrarSesion()
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    TarjetaResumen(resumen, generandoResumen)
                }

                item {
                    TituloSeccion("Clientes", "Nuevo cliente", alNuevoCliente, activo = cargandoDatos == null)
                }
                cargandoDatos?.let { mensaje ->
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text(mensaje, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (clientes.isEmpty() && cargandoDatos == null) {
                    item {
                        Text(
                            "Todavia no hay clientes registrados",
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                items(clientes, key = { "cliente-${it.correo}" }) { cliente ->
                    TarjetaCliente(cliente, Modifier.animateItem())
                }

                item {
                    TituloSeccion("Pedidos", "Nuevo pedido", alNuevoPedido, activo = clientes.isNotEmpty() && cargandoDatos == null)
                }
                if (pedidos.isEmpty() && cargandoDatos == null) {
                    item {
                        Text(
                            "Todavia no hay pedidos",
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                itemsIndexed(pedidos, key = { i, _ -> "pedido-$i" }) { _, pedido ->
                    TarjetaPedido(pedido, Modifier.animateItem())
                }
            }
        }
    }
}

@Composable
fun OpcionMenu(texto: String, icono: ImageVector, activa: Boolean = true, alPresionar: () -> Unit) {
    DropdownMenuItem(
        text = { Text(texto) },
        leadingIcon = { Icon(icono, contentDescription = null) },
        onClick = alPresionar,
        enabled = activa
    )
}

@Composable
fun TarjetaResumen(resumen: Resumen?, generando: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Resumen del dia", style = MaterialTheme.typography.titleMedium)

            AnimatedVisibility(
                visible = generando,
                enter = fadeIn(animationSpec = tween(DURACION_SALIDA)),
                exit = fadeOut(animationSpec = tween(DURACION_SALIDA))
            ) {
                MensajeCarga("Generando resumen...", Modifier.padding(vertical = 24.dp))
            }

            AnimatedVisibility(
                visible = !generando && resumen != null,
                enter = fadeIn(animationSpec = tween(DURACION_ENTRADA, delayMillis = DURACION_SALIDA)),
                exit = fadeOut(animationSpec = tween(DURACION_SALIDA))
            ) {
                if (resumen != null) DatosResumen(resumen)
            }
        }
    }
}

@Composable
fun DatosResumen(resumen: Resumen) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Numero(resumen.clientes, "Clientes registrados", Modifier.weight(1f))
            Numero(resumen.pedidos, "Pedidos realizados", Modifier.weight(1f))
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
        Row(modifier = Modifier.fillMaxWidth()) {
            Dato("Total vendido", pesos(resumen.totalVendido), Modifier.weight(1f))
            Dato("Lo mas pedido", resumen.masPedido ?: "-", Modifier.weight(1f))
        }
        Dato("Ultimo cliente registrado", resumen.ultimoCliente ?: "ninguno todavia")
    }
}

@Composable
fun Dato(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
        Text(valor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Numero(valor: Int, etiqueta: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text("$valor", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun TituloSeccion(titulo: String, textoBoton: String, alPresionar: () -> Unit, activo: Boolean = true) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(titulo, style = MaterialTheme.typography.titleLarge)
        FilledTonalButton(onClick = alPresionar, enabled = activo) { Text("+ $textoBoton") }
    }
}

@Composable
fun TarjetaCliente(cliente: Cliente, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // circulo con la inicial del nombre
            Box(
                modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(cliente.nombre.take(1).uppercase(), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
            Column {
                Text(cliente.nombre, fontWeight = FontWeight.Bold)
                Text(cliente.correo, style = MaterialTheme.typography.bodyMedium)
                Text(cliente.telefono, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun TarjetaPedido(pedido: Pedido, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(pedido.cliente.nombre, fontWeight = FontWeight.Bold)
                Text("${pedido.fecha}", style = MaterialTheme.typography.bodyMedium)
            }
            for ((producto, cantidad) in pedido.cantidades()) {
                Text("$cantidad x ${producto.nombre}", style = MaterialTheme.typography.bodyMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total con IVA")
                Text(pesos(pedido.total), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
