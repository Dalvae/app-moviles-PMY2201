package com.example.pizzeria.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// muestra el mensaje del viewmodel como snackbar y avisa cuando ya se mostro
@Composable
fun recordarSnackbar(mensaje: String?, alMostrar: () -> Unit): SnackbarHostState {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            snackbar.showSnackbar(mensaje)
            alMostrar()
        }
    }
    return snackbar
}

@Composable
fun DialogoConfirmar(titulo: String, texto: String, textoConfirmar: String, alConfirmar: () -> Unit, alCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { TextButton(onClick = alConfirmar) { Text(textoConfirmar) } },
        dismissButton = { TextButton(onClick = alCancelar) { Text("Cancelar") } }
    )
}

@Composable
fun CampoBusqueda(texto: String, etiqueta: String, alCambiar: (String) -> Unit) {
    OutlinedTextField(
        value = texto,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (texto.isNotEmpty()) {
                IconButton(onClick = { alCambiar("") }) { Icon(Icons.Default.Clear, contentDescription = "Borrar busqueda") }
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

// fila de chips que se puede deslizar, null es "Todos"
@Composable
fun <T> FiltroChips(opciones: List<T>, seleccion: T?, texto: (T) -> String, alElegir: (T?) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(selected = seleccion == null, onClick = { alElegir(null) }, label = { Text("Todos") })
        for (opcion in opciones) {
            FilterChip(selected = seleccion == opcion, onClick = { alElegir(opcion) }, label = { Text(texto(opcion)) })
        }
    }
}

@Composable
fun <T> MenuOrden(opciones: List<T>, seleccion: T, texto: (T) -> String, alElegir: (T) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { abierto = true }) {
            Text("Orden: ${texto(seleccion)}")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            for (opcion in opciones) {
                DropdownMenuItem(text = { Text(texto(opcion)) }, onClick = {
                    abierto = false
                    alElegir(opcion)
                })
            }
        }
    }
}
