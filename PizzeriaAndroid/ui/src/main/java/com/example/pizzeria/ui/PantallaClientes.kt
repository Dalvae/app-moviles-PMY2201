package com.example.pizzeria.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.OrdenClientes
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.filtrarClientes

@Composable
fun PantallaClientes(
    clientes: List<Cliente>,
    pedidos: List<Pedido>,
    guardando: String?,
    mensaje: String?,
    alNuevoCliente: () -> Unit,
    alEditar: (Cliente) -> Unit,
    alEliminar: (Cliente) -> Unit,
    alMostrarMensaje: () -> Unit,
    alVolver: () -> Unit
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var orden by rememberSaveable { mutableStateOf(OrdenClientes.NOMBRE) }
    var porEliminar by remember { mutableStateOf<Cliente?>(null) }
    // solo se recalcula si cambia algo de lo que depende
    val visibles = remember(clientes, pedidos, busqueda, orden) { filtrarClientes(clientes, pedidos, busqueda, orden) }
    val pedidosPorCliente = remember(pedidos) { pedidos.groupingBy { it.cliente.id }.eachCount() }
    val snackbar = recordarSnackbar(mensaje, alMostrarMensaje)

    Scaffold(
        topBar = { BarraFormulario("Clientes", alVolver) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { TituloSeccion("${clientes.size} clientes", "Nuevo cliente", alNuevoCliente, activo = guardando == null) }
                item { CampoBusqueda(busqueda, "Buscar por nombre, correo o telefono") { busqueda = it } }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuOrden(OrdenClientes.entries, orden, { it.texto }) { orden = it }
                        Text("${visibles.size} de ${clientes.size}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                guardando?.let { texto ->
                    item {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(texto, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (visibles.isEmpty()) {
                    item {
                        Text(
                            if (clientes.isEmpty()) "Todavia no hay clientes registrados" else "Ningun cliente coincide con la busqueda",
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                items(visibles, key = { it.id }) { cliente ->
                    TarjetaCliente(
                        cliente = cliente,
                        pedidos = pedidosPorCliente[cliente.id] ?: 0,
                        activo = guardando == null,
                        alEditar = { alEditar(cliente) },
                        alEliminar = { porEliminar = cliente },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    porEliminar?.let { cliente ->
        DialogoConfirmar(
            titulo = "Eliminar cliente",
            texto = "Se eliminara a ${cliente.nombre}. Sus pedidos entregados quedan en el historial.",
            textoConfirmar = "Eliminar",
            alConfirmar = {
                porEliminar = null
                alEliminar(cliente)
            },
            alCancelar = { porEliminar = null }
        )
    }
}

@Composable
fun TarjetaCliente(cliente: Cliente, pedidos: Int, activo: Boolean, alEditar: () -> Unit, alEliminar: () -> Unit, modifier: Modifier = Modifier) {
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
            Column(modifier = Modifier.weight(1f)) {
                Text(cliente.nombre, fontWeight = FontWeight.Bold)
                Text(cliente.correo, style = MaterialTheme.typography.bodyMedium)
                Text(cliente.telefono, style = MaterialTheme.typography.bodyMedium)
                if (cliente.direccion.isNotEmpty()) Text(cliente.direccion, style = MaterialTheme.typography.bodySmall)
                if (cliente.preferencias.isNotEmpty()) Text("Prefiere: ${cliente.preferencias}", style = MaterialTheme.typography.bodySmall)
                Text("$pedidos pedidos", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = alEditar, enabled = activo) { Icon(Icons.Default.Edit, contentDescription = "Editar cliente") }
            IconButton(onClick = alEliminar, enabled = activo) { Icon(Icons.Default.Delete, contentDescription = "Eliminar cliente") }
        }
    }
}
