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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeria.datos.EstadoPedido
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.Repartidor

@Composable
fun PantallaRepartidores(repartidores: List<Repartidor>, pedidos: List<Pedido>, alVolver: () -> Unit) {
    val enCamino = pedidos.filter { it.estado == EstadoPedido.EN_CAMINO }

    Scaffold(topBar = { BarraFormulario("Repartidores", alVolver) }) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("${enCamino.size} pedidos en camino", style = MaterialTheme.typography.titleLarge)
                }
                items(repartidores, key = { it.nombre }) { repartidor ->
                    val entregas = enCamino.filter { it.repartidor == repartidor.nombre }
                    val hechas = pedidos.count { it.repartidor == repartidor.nombre && it.estado == EstadoPedido.ENTREGADO }
                    TarjetaRepartidor(repartidor, entregas, hechas)
                }
            }
        }
    }
}

@Composable
fun TarjetaRepartidor(repartidor: Repartidor, entregas: List<Pedido>, hechas: Int) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // verde si esta libre, amarillo si va repartiendo
            val color = if (entregas.isEmpty()) Color(0xFF3B6939) else Color(0xFFE0A100)
            Box(modifier = Modifier.size(14.dp).background(color, CircleShape))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(repartidor.nombre, fontWeight = FontWeight.Bold)
                Text("${repartidor.vehiculo}  ${repartidor.telefono}", style = MaterialTheme.typography.bodyMedium)
                if (entregas.isEmpty()) {
                    Text("Disponible", style = MaterialTheme.typography.bodyMedium)
                }
                for (pedido in entregas) {
                    Text("Llevando #${pedido.id} a ${pedido.direccion}", style = MaterialTheme.typography.bodyMedium)
                }
                Text("$hechas entregas hechas", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
