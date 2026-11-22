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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.utilidades.pesos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    clientes: List<Cliente>,
    pedidos: List<Pedido>,
    cargando: Boolean,
    alNuevoCliente: () -> Unit,
    alNuevoPedido: () -> Unit,
    alCargarDatos: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pizzeria") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                TarjetaResumen(clientes, pedidos)
            }

            item {
                TituloSeccion("Clientes", "Nuevo cliente", alNuevoCliente)
            }
            if (clientes.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Todavia no hay clientes registrados")
                        OutlinedButton(onClick = alCargarDatos, enabled = !cargando) {
                            Text("Cargar datos de prueba")
                        }
                        if (cargando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            items(clientes) { cliente ->
                TarjetaCliente(cliente)
            }

            item {
                TituloSeccion("Pedidos", "Nuevo pedido", alNuevoPedido, activo = clientes.isNotEmpty())
            }
            if (pedidos.isEmpty()) {
                item {
                    Text(
                        "Todavia no hay pedidos",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
            items(pedidos) { pedido ->
                TarjetaPedido(pedido)
            }
        }
    }
}

@Composable
fun TarjetaResumen(clientes: List<Cliente>, pedidos: List<Pedido>) {
    val ultimo = clientes.lastOrNull()?.nombre ?: "ninguno todavia"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Resumen del dia", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth()) {
                Numero(clientes.size, "Clientes registrados", Modifier.weight(1f))
                Numero(pedidos.size, "Pedidos realizados", Modifier.weight(1f))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
            Column {
                Text("Ultimo cliente registrado", style = MaterialTheme.typography.labelMedium)
                Text(ultimo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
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
fun TarjetaCliente(cliente: Cliente) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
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
fun TarjetaPedido(pedido: Pedido) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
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
