package com.example.pizzeria.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.Resumen
import com.example.pizzeria.utilidades.pesos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    usuario: String?,
    resumen: Resumen?,
    generandoResumen: Boolean,
    cargandoDatos: String?,
    alVerPedidos: () -> Unit,
    alVerClientes: () -> Unit,
    alVerRepartidores: () -> Unit,
    alNuevoCliente: () -> Unit,
    alNuevoPedido: () -> Unit,
    alVerProductos: () -> Unit,
    alActualizarResumen: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }
    val listo = cargandoDatos == null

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
                            OpcionMenu("Nuevo cliente", Icons.Default.Person, activa = listo) {
                                menuAbierto = false
                                alNuevoCliente()
                            }
                            OpcionMenu("Nuevo pedido", Icons.Default.ShoppingCart, activa = listo) {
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Bienvenida() }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BotonInicio("Pedidos", Icons.Default.ShoppingCart, listo, alVerPedidos, Modifier.weight(1f))
                        BotonInicio("Clientes", Icons.Default.Person, listo, alVerClientes, Modifier.weight(1f))
                        BotonInicio("Repartidores", Icons.Default.LocationOn, listo, alVerRepartidores, Modifier.weight(1f))
                    }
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

                item { TarjetaResumen(resumen, generandoResumen) }
            }
        }
    }
}

@Composable
fun Bienvenida() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.logo_pizzeria),
                contentDescription = "Logo de la pizzeria",
                modifier = Modifier.size(80.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Pizzeria", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Toma pedidos, despachalos con un repartidor y la app le avisa al cliente cuando su pizza va en camino y cuando llega.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun BotonInicio(texto: String, icono: ImageVector, activo: Boolean, alPresionar: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(
        onClick = alPresionar,
        enabled = activo,
        modifier = modifier.height(72.dp),
        contentPadding = PaddingValues(4.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icono, contentDescription = null)
            Text(texto, style = MaterialTheme.typography.labelMedium, maxLines = 1)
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
