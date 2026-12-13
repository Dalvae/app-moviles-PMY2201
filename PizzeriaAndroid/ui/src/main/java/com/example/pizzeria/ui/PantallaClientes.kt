package com.example.pizzeria.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.Cliente

@Composable
fun PantallaClientes(clientes: List<Cliente>, alNuevoCliente: () -> Unit, alVolver: () -> Unit) {
    Scaffold(topBar = { BarraFormulario("Clientes", alVolver) }) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { TituloSeccion("${clientes.size} clientes", "Nuevo cliente", alNuevoCliente) }
                if (clientes.isEmpty()) {
                    item {
                        Text(
                            "Todavia no hay clientes registrados",
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                items(clientes, key = { it.correo }) { cliente ->
                    TarjetaCliente(cliente, Modifier.animateItem())
                }
            }
        }
    }
}
