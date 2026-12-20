package com.example.pizzeria.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.pizzeria.utilidades.errorClave

// paso 1: usuario o correo -> codigo. paso 2: codigo + clave nueva
@Composable
fun PantallaRecuperarClave(
    recuperando: Boolean,
    correoEnviado: String?,
    error: String?,
    alPedirCodigo: (String) -> Unit,
    alCambiarClave: (String, String, String) -> Unit,
    alVolver: () -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var revisarUsuario by remember { mutableStateOf(false) }
    var revisarCodigo by remember { mutableStateOf(false) }
    val errorUsuario = if (revisarUsuario && usuario.isBlank()) "Escribe tu usuario o tu correo" else null
    val errorCodigo = if (revisarCodigo && codigo.length != 6) "El codigo tiene 6 numeros" else null
    val errorNueva = if (nueva.isNotEmpty() || revisarCodigo) errorClave(nueva) else null
    val errorConfirmacion = if ((confirmacion.isNotEmpty() || revisarCodigo) && confirmacion != nueva) "Las claves no coinciden" else null

    Scaffold(topBar = { BarraFormulario("Recuperar clave", alVolver) }) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 420.dp)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedVisibility(
                visible = correoEnviado == null,
                enter = fadeIn(tween(DURACION_ENTRADA, delayMillis = DURACION_SALIDA)),
                exit = fadeOut(tween(DURACION_SALIDA))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Escribe tu usuario o tu correo y te mandamos un codigo de 6 numeros.")
                    OutlinedTextField(
                        value = usuario,
                        onValueChange = { usuario = it },
                        label = { Text("Usuario o correo") },
                        isError = errorUsuario != null,
                        supportingText = errorUsuario?.let { e -> { Text(e) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false),
                        enabled = !recuperando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = {
                        revisarUsuario = true
                        if (usuario.isNotBlank()) alPedirCodigo(usuario)
                    }, enabled = !recuperando, modifier = Modifier.fillMaxWidth()) {
                        Text("Enviar codigo")
                    }
                }
            }

            AnimatedVisibility(
                visible = correoEnviado != null,
                enter = fadeIn(tween(DURACION_ENTRADA, delayMillis = DURACION_SALIDA)),
                exit = fadeOut(tween(DURACION_SALIDA))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Enviamos el codigo a ${correoEnviado ?: ""} (en esta version llega como notificacion).")
                    OutlinedTextField(
                        value = codigo,
                        onValueChange = { if (it.length <= 6) codigo = it.filter { c -> c.isDigit() } },
                        label = { Text("Codigo") },
                        isError = errorCodigo != null,
                        supportingText = errorCodigo?.let { e -> { Text(e) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        enabled = !recuperando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nueva,
                        onValueChange = { nueva = it },
                        label = { Text("Clave nueva") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = errorNueva != null,
                        supportingText = { Text(errorNueva ?: "Minimo 6 caracteres, con letras y numeros") },
                        enabled = !recuperando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmacion,
                        onValueChange = { confirmacion = it },
                        label = { Text("Repite la clave") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = errorConfirmacion != null,
                        supportingText = errorConfirmacion?.let { e -> { Text(e) } },
                        enabled = !recuperando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = {
                        revisarCodigo = true
                        if (errorCodigo == null && codigo.length == 6 && errorClave(nueva) == null && confirmacion == nueva) alCambiarClave(codigo, nueva, confirmacion)
                    }, enabled = !recuperando, modifier = Modifier.fillMaxWidth()) {
                        Text("Cambiar clave")
                    }
                    TextButton(onClick = { alPedirCodigo(usuario) }, enabled = !recuperando && usuario.isNotBlank()) {
                        Text("Mandar otro codigo")
                    }
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (recuperando) MensajeCarga("Un momento...")
        }
    }
}
