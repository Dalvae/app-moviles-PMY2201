package com.example.pizzeria.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Actividad
import com.example.pizzeria.datos.TipoActividad
import com.example.pizzeria.datos.filtrarActividades

// registro de todo lo que pasa en la app, se actualiza solo
@Composable
fun PantallaActividades(
    actividades: List<Actividad>,
    alAgregarNota: (texto: String, pedidoId: Int?) -> String?,
    alEditarNota: (id: Int, texto: String) -> String?,
    alVolver: () -> Unit
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf<TipoActividad?>(null) }
    var numeroPedido by rememberSaveable { mutableStateOf("") }
    var nuevaNota by remember { mutableStateOf(false) }
    var notaEditada by remember { mutableStateOf<Actividad?>(null) }
    val visibles = remember(actividades, busqueda, tipo, numeroPedido) {
        filtrarActividades(actividades, busqueda, tipo, numeroPedido.toIntOrNull())
    }

    Scaffold(
        topBar = { BarraFormulario("Registro de actividades", alVolver) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nuevaNota = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nota") }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Text("${actividades.size} registros", style = MaterialTheme.typography.titleLarge) }
                item { CampoBusqueda(busqueda, "Buscar en el registro") { busqueda = it } }
                item {
                    OutlinedTextField(
                        value = numeroPedido,
                        onValueChange = { numeroPedido = it.filter { c -> c.isDigit() } },
                        label = { Text("Solo del pedido # (opcional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item { FiltroChips(TipoActividad.entries, tipo, { it.texto }) { tipo = it } }
                if (visibles.isEmpty()) {
                    item { Text("No hay registros con ese filtro", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
                }
                items(visibles, key = { it.id }) { actividad ->
                    val editable = actividad.tipo == TipoActividad.NOTA
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth().animateItem()
                            .then(if (editable) Modifier.clickable { notaEditada = actividad } else Modifier)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            FilaActividad(actividad)
                            if (actividad.pedidoId != null) Text("Pedido #${actividad.pedidoId}", style = MaterialTheme.typography.labelSmall)
                            if (editable) Text("Toca para editar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (nuevaNota) {
        DialogoNota(
            titulo = "Nueva nota",
            textoInicial = "",
            pedidoInicial = numeroPedido,
            pedirPedido = true,
            alGuardar = { texto, pedido -> alAgregarNota(texto, pedido.toIntOrNull()) },
            alCerrar = { nuevaNota = false }
        )
    }
    notaEditada?.let { nota ->
        DialogoNota(
            titulo = "Editar nota",
            textoInicial = nota.descripcion.removeSuffix(" (editada)"),
            pedidoInicial = "",
            pedirPedido = false,
            alGuardar = { texto, _ -> alEditarNota(nota.id, texto) },
            alCerrar = { notaEditada = null }
        )
    }
}

@Composable
fun DialogoNota(
    titulo: String,
    textoInicial: String,
    pedidoInicial: String,
    pedirPedido: Boolean,
    alGuardar: (String, String) -> String?,
    alCerrar: () -> Unit
) {
    var texto by remember { mutableStateOf(textoInicial) }
    var pedido by remember { mutableStateOf(pedidoInicial) }
    var error by remember { mutableStateOf<String?>(null) }
    // el error sale debajo del campo que corresponde
    val errorPedido = error?.takeIf { it.startsWith("El pedido") }
    val errorNota = error?.takeIf { errorPedido == null }
    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text(titulo) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = {
                        texto = it
                        error = null
                    },
                    label = { Text("Nota") },
                    isError = errorNota != null,
                    supportingText = { Text(errorNota ?: "${texto.length}/200") },
                    placeholder = { Text("Ej: el cliente llamo para cambiar la direccion") }
                )
                if (pedirPedido) {
                    OutlinedTextField(
                        value = pedido,
                        onValueChange = {
                            pedido = it.filter { c -> c.isDigit() }
                            error = null
                        },
                        label = { Text("Pedido # (opcional)") },
                        isError = errorPedido != null,
                        supportingText = errorPedido?.let { e -> { Text(e) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                error = alGuardar(texto, pedido)
                if (error == null) alCerrar()
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = alCerrar) { Text("Cancelar") } }
    )
}
