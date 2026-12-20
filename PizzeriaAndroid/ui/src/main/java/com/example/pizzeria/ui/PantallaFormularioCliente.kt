package com.example.pizzeria.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.utilidades.errorCorreo
import com.example.pizzeria.utilidades.errorDireccion
import com.example.pizzeria.utilidades.errorNombre
import com.example.pizzeria.utilidades.errorTelefono

// sirve para crear (cliente = null) y para editar
@Composable
fun PantallaFormularioCliente(
    cliente: Cliente?,
    guardando: String?,
    alGuardar: (nombre: String, correo: String, telefono: String, direccion: String, preferencias: String) -> String?,
    alVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf(cliente?.nombre ?: "") }
    var correo by remember { mutableStateOf(cliente?.correo ?: "") }
    var telefono by remember { mutableStateOf(cliente?.telefono ?: "") }
    var direccion by remember { mutableStateOf(cliente?.direccion ?: "") }
    var preferencias by remember { mutableStateOf(cliente?.preferencias ?: "") }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    // los errores de cada campo salen cuando se escribe en el o despues de tocar guardar
    var intentoGuardar by remember { mutableStateOf(false) }
    var tocados by remember { mutableStateOf(setOf<String>()) }
    fun mostrar(campo: String) = intentoGuardar || campo in tocados
    val errores = mapOf(
        "nombre" to errorNombre(nombre),
        "correo" to (errorCorreo(correo) ?: mensajeError?.takeIf { it.contains("correo") }),
        "telefono" to errorTelefono(telefono),
        "direccion" to errorDireccion(direccion)
    ).filter { (campo, error) -> error != null && mostrar(campo) }

    Scaffold(topBar = { BarraFormulario(if (cliente == null) "Nuevo cliente" else "Editar cliente", alVolver) }) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 640.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    tocados = tocados + "nombre"
                    mensajeError = null
                },
                isError = errores["nombre"] != null,
                supportingText = errores["nombre"]?.let { error -> { Text(error) } },
                label = { Text("Nombre") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = correo,
                onValueChange = {
                    correo = it
                    tocados = tocados + "correo"
                    mensajeError = null
                },
                isError = errores["correo"] != null,
                supportingText = errores["correo"]?.let { error -> { Text(error) } },
                label = { Text("Correo") },
                placeholder = { Text("nombre@dominio.com") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = telefono,
                onValueChange = {
                    telefono = it
                    tocados = tocados + "telefono"
                    mensajeError = null
                },
                isError = errores["telefono"] != null,
                supportingText = errores["telefono"]?.let { error -> { Text(error) } },
                label = { Text("Telefono") },
                placeholder = { Text("912345678") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = direccion,
                onValueChange = {
                    direccion = it
                    tocados = tocados + "direccion"
                    mensajeError = null
                },
                isError = errores["direccion"] != null,
                supportingText = errores["direccion"]?.let { error -> { Text(error) } },
                label = { Text("Direccion") },
                placeholder = { Text("Los Leones 1240, Providencia") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = preferencias,
                onValueChange = { preferencias = it },
                label = { Text("Preferencias de compra (opcional)") },
                placeholder = { Text("Ej: masa delgada, sin cebolla") },
                modifier = Modifier.fillMaxWidth()
            )

            // abajo solo sale si no es de un campo
            mensajeError?.takeIf { it !in errores.values }?.let { mensaje ->
                Text(mensaje, color = MaterialTheme.colorScheme.error)
            }

            guardando?.let { mensaje ->
                MensajeCarga(mensaje)
            }

            Button(
                onClick = {
                    intentoGuardar = true
                    mensajeError = alGuardar(nombre, correo, telefono, direccion, preferencias)
                },
                enabled = guardando == null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (cliente == null) "Guardar cliente" else "Guardar cambios")
            }
        }
    }
}
