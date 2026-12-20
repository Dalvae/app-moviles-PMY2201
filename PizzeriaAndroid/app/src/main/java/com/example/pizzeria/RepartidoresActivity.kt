package com.example.pizzeria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeria.ui.PantallaRepartidores
import com.example.pizzeria.ui.theme.PizzeriaTheme
import com.example.pizzeria.viewmodel.PedidosViewModel

class RepartidoresActivity : ComponentActivity() {

    private val pedidosViewModel: PedidosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTheme {
                // los pedidos llegan en vivo, cuando el servicio entrega uno el repartidor queda disponible
                val pedidos by pedidosViewModel.pedidos.observeAsState(emptyList())
                PantallaRepartidores(
                    repartidores = pedidosViewModel.repartidores(),
                    pedidos = pedidos,
                    alVolver = ::finish
                )
            }
        }
    }
}
