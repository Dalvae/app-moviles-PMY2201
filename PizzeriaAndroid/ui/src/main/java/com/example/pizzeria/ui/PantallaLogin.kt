package com.example.pizzeria.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun PantallaLogin(
    validando: Boolean,
    errorLogin: String?,
    avisoLogin: String?,
    alIngresar: (String, String) -> Unit,
    alEditar: () -> Unit,
    alRecuperar: () -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var revisarCampos by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 420.dp)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Pizzeria",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Image(
                painter = painterResource(R.drawable.logo_pizzeria),
                contentDescription = "Logo de la pizzeria",
                modifier = Modifier.size(96.dp)
            )
            Text("Ingresa para ver tus pedidos o administrar la pizzeria")

            OutlinedTextField(
                value = usuario,
                onValueChange = {
                    usuario = it
                    alEditar()
                },
                label = { Text("Usuario") },
                isError = revisarCampos && usuario.isBlank(),
                supportingText = if (revisarCampos && usuario.isBlank()) ({ Text("Escribe tu usuario") }) else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false
                ),
                enabled = !validando,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clave,
                onValueChange = {
                    clave = it
                    alEditar()
                },
                label = { Text("Clave") },
                isError = revisarCampos && clave.isBlank(),
                supportingText = if (revisarCampos && clave.isBlank()) ({ Text("Escribe tu clave") }) else null,
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                enabled = !validando,
                modifier = Modifier.fillMaxWidth()
            )

            errorLogin?.let { mensaje ->
                Text(mensaje, color = MaterialTheme.colorScheme.error)
            }
            avisoLogin?.let { mensaje ->
                Text(mensaje, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
            }

            if (validando) {
                MensajeCarga("Validando credenciales...")
            }

            Button(
                onClick = {
                    revisarCampos = true
                    if (usuario.isNotBlank() && clave.isNotBlank()) {
                        alIngresar(usuario, clave)
                    }
                },
                enabled = !validando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ingresar")
            }

            TextButton(onClick = alRecuperar, enabled = !validando) {
                Text("Olvidaste tu clave?")
            }

            Text("Personal: admin / pizza123   Cliente: vale / vale123", style = MaterialTheme.typography.bodySmall)
        }
    }
}
