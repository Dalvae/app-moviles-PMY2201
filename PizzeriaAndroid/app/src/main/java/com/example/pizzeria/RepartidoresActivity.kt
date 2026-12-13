package com.example.pizzeria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeria.datos.PizzeriaCompartida
import com.example.pizzeria.ui.PantallaRepartidores
import com.example.pizzeria.ui.theme.PizzeriaTheme

class RepartidoresActivity : ComponentActivity() {

    private val pizzeriaViewModel: PizzeriaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTheme {
                // los pedidos llegan en vivo, cuando el servicio entrega uno el repartidor queda disponible
                val estado by pizzeriaViewModel.estado.observeAsState(EstadoPizzeria())
                PantallaRepartidores(
                    repartidores = PizzeriaCompartida.pizzeria.repartidores(),
                    pedidos = estado.pedidos,
                    alVolver = ::finish
                )
            }
        }
    }
}
