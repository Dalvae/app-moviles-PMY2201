package com.example.pizzeria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeria.ui.PantallaInicio
import com.example.pizzeria.ui.PantallaNuevoCliente
import com.example.pizzeria.ui.PantallaNuevoPedido
import com.example.pizzeria.ui.theme.PizzeriaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTheme {
                AppPizzeria()
            }
        }
    }
}

enum class Pantalla { INICIO, NUEVO_CLIENTE, NUEVO_PEDIDO }

@Composable
fun AppPizzeria(
    pizzeriaViewModel: PizzeriaViewModel = viewModel()
) {
    val estado by pizzeriaViewModel.estado.observeAsState(EstadoPizzeria())
    var pantalla by rememberSaveable { mutableStateOf(Pantalla.INICIO) }

    BackHandler(enabled = pantalla != Pantalla.INICIO) { pantalla = Pantalla.INICIO }

    when (pantalla) {
        Pantalla.INICIO -> PantallaInicio(
            clientes = estado.clientes,
            pedidos = estado.pedidos,
            cargando = estado.cargando,
            alNuevoCliente = { pantalla = Pantalla.NUEVO_CLIENTE },
            alNuevoPedido = { pantalla = Pantalla.NUEVO_PEDIDO },
            alCargarDatos = pizzeriaViewModel::cargarDatosDePrueba
        )

        Pantalla.NUEVO_CLIENTE -> PantallaNuevoCliente(
            alGuardar = pizzeriaViewModel::registrarCliente,
            alVolver = { pantalla = Pantalla.INICIO }
        )

        Pantalla.NUEVO_PEDIDO -> PantallaNuevoPedido(
            clientes = estado.clientes,
            menu = pizzeriaViewModel.menu,
            alGuardar = pizzeriaViewModel::agregarPedido,
            alVolver = { pantalla = Pantalla.INICIO }
        )
    }
}
