package com.example.pizzeria.ui

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.FilterChip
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
import com.example.pizzeria.datos.Categoria
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.Pizza
import com.example.pizzeria.datos.PreferenciaEntrega
import com.example.pizzeria.datos.Producto
import com.example.pizzeria.datos.Tamano
import com.example.pizzeria.utilidades.errorDireccion
import com.example.pizzeria.utilidades.pesos

// sirve para crear (pedido = null) y para editar uno en preparacion
@Composable
fun PantallaFormularioPedido(
    pedido: Pedido?,
    clientes: List<Cliente>,
    menu: List<Producto>,
    cargandoMenu: Boolean,
    guardando: String?,
    alGuardar: (Cliente, List<Producto>, String, Tamano, PreferenciaEntrega, String) -> String?,
    alVolver: () -> Unit
) {
    var cliente by remember { mutableStateOf(pedido?.cliente ?: clientes.last()) }
    var carrito by remember { mutableStateOf(pedido?.productos ?: listOf()) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var direccion by remember { mutableStateOf(pedido?.direccion ?: cliente.direccion) }
    var direccionTocada by remember { mutableStateOf(false) }
    var direccionEscrita by remember { mutableStateOf(pedido != null) }
    var tamano by remember { mutableStateOf(pedido?.tamano ?: Tamano.MEDIANA) }
    var entrega by remember { mutableStateOf(pedido?.entrega ?: PreferenciaEntrega.LO_ANTES_POSIBLE) }
    var notas by remember { mutableStateOf(pedido?.notas ?: "") }
    val errorDeDireccion = errorDireccion(direccion)
    val pizzas = carrito.count { it.categoria == Categoria.PIZZA }

    Scaffold(
        topBar = { BarraFormulario(if (pedido == null) "Nuevo pedido" else "Editar pedido #${pedido.id}", alVolver) },
        bottomBar = {
            Surface(tonalElevation = 3.dp, modifier = Modifier.navigationBarsPadding().imePadding()) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    mensajeError?.let { mensaje ->
                        Text(mensaje, color = MaterialTheme.colorScheme.error)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${carrito.size} productos")
                        Text("Subtotal ${pesos(carrito.sumOf { it.precio } + pizzas * tamano.ajuste)}", fontWeight = FontWeight.Bold)
                    }
                    guardando?.let { mensaje ->
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(mensaje)
                    }
                    Button(
                        onClick = {
                            direccionTocada = true
                            mensajeError = alGuardar(cliente, carrito, direccion, tamano, entrega, notas)
                        },
                        enabled = guardando == null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (pedido == null) "Guardar pedido" else "Guardar cambios")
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
                    val elegir = {
                        cliente = opcion
                        // si no se habia escrito otra direccion se usa la del cliente
                        if (!direccionEscrita) direccion = opcion.direccion
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().selectable(selected = opcion.id == cliente.id, onClick = elegir),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = opcion.id == cliente.id, onClick = elegir)
                        Column {
                            Text(opcion.nombre)
                            if (opcion.preferencias.isNotEmpty()) {
                                Text("Prefiere: ${opcion.preferencias}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // el error sale mientras se escribe, no hay que esperar a guardar
            OutlinedTextField(
                value = direccion,
                onValueChange = {
                    direccion = it
                    direccionTocada = true
                    direccionEscrita = true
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

            Text("Tamano", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (opcion in Tamano.entries) {
                    val ajuste = when {
                        opcion.ajuste > 0 -> " +${pesos(opcion.ajuste)}"
                        opcion.ajuste < 0 -> " -${pesos(-opcion.ajuste)}"
                        else -> ""
                    }
                    FilterChip(selected = tamano == opcion, onClick = { tamano = opcion }, label = { Text(opcion.texto + ajuste) })
                }
            }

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
                            if (producto is Pizza) {
                                Text(producto.ingredientes.joinToString(), style = MaterialTheme.typography.bodySmall)
                            }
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

            Text("Preferencia de entrega", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            for (opcion in PreferenciaEntrega.entries) {
                Row(
                    modifier = Modifier.fillMaxWidth().selectable(selected = entrega == opcion, onClick = { entrega = opcion }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = entrega == opcion, onClick = { entrega = opcion })
                    Text(opcion.texto)
                }
            }

            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas para la cocina o el repartidor") },
                placeholder = { Text("Ej: sin cebolla, depto 302") },
                supportingText = { Text("${notas.length}/120") },
                isError = notas.length > 120,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
