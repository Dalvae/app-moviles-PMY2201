package com.example.pizzeria.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.Producto
import com.example.pizzeria.utilidades.errorDireccion
import com.example.pizzeria.utilidades.pesos

@Composable
fun PantallaNuevoPedido(
    clientes: List<Cliente>,
    menu: List<Producto>,
    cargandoMenu: Boolean,
    guardando: String?,
    alGuardar: (Cliente, List<Producto>, String) -> String?,
    alVolver: () -> Unit
) {
    var cliente by remember { mutableStateOf(clientes.last()) }
    var carrito by remember { mutableStateOf(listOf<Producto>()) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var direccion by remember { mutableStateOf("") }
    var direccionTocada by remember { mutableStateOf(false) }
    val errorDeDireccion = errorDireccion(direccion)

    Scaffold(
        topBar = { BarraFormulario("Nuevo pedido", alVolver) },
        bottomBar = {
            Surface(tonalElevation = 3.dp, modifier = Modifier.navigationBarsPadding().imePadding()) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    mensajeError?.let { mensaje ->
                        Text(mensaje, color = MaterialTheme.colorScheme.error)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${carrito.size} productos")
                        Text("Subtotal ${pesos(carrito.sumOf { it.precio })}", fontWeight = FontWeight.Bold)
                    }
                    guardando?.let { mensaje ->
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(mensaje)
                    }
                    Button(
                        onClick = {
                            direccionTocada = true
                            mensajeError = alGuardar(cliente, carrito, direccion)
                        },
                        enabled = guardando == null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar pedido")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 640.dp)
                .padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Cliente", style = MaterialTheme.typography.titleMedium)
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                for (opcion in clientes) {
                    Row(
                        modifier = Modifier.fillMaxWidth().selectable(selected = opcion == cliente, onClick = { cliente = opcion }),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = opcion == cliente, onClick = { cliente = opcion })
                        Text(opcion.nombre)
                    }
                }
            }

            // el error sale mientras se escribe, no hay que esperar a guardar
            OutlinedTextField(
                value = direccion,
                onValueChange = {
                    direccion = it
                    direccionTocada = true
                    mensajeError = null
                },
                label = { Text("Direccion de entrega") },
                placeholder = { Text("Ej: Los Leones 1240, Providencia") },
                singleLine = true,
                isError = direccionTocada && errorDeDireccion != null,
                supportingText = {
                    if (direccionTocada && errorDeDireccion != null) Text(errorDeDireccion)
                    else if (direccionTocada) Text("Direccion ok")
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )

            Text("Productos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            if (cargandoMenu) {
                MensajeCarga("Cargando productos...", Modifier.padding(vertical = 16.dp))
            }
            for (producto in menu) {
                val cantidad = carrito.count { it == producto }
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(producto.nombre, fontWeight = FontWeight.Bold)
                            val promo = if (producto.enPromocion) "  -${producto.descuento}% promo" else ""
                            Text("${pesos(producto.precio)}$promo", style = MaterialTheme.typography.bodyMedium)
                        }
                        FilledTonalIconButton(onClick = { carrito = carrito - producto }, enabled = cantidad > 0) { Text("-") }
                        Text("$cantidad", fontWeight = FontWeight.Bold)
                        FilledTonalIconButton(onClick = {
                            carrito = carrito + producto
                            mensajeError = null
                        }) { Text("+") }
                    }
                }
            }
        }
    }
}
