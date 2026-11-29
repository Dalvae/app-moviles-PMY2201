package com.example.pizzeria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeria.ui.PantallaInicio
import com.example.pizzeria.ui.PantallaLogin
import com.example.pizzeria.ui.PantallaNuevoCliente
import com.example.pizzeria.ui.PantallaNuevoPedido
import com.example.pizzeria.ui.PantallaProductos
import com.example.pizzeria.ui.TransicionPantalla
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

enum class Pantalla { LOGIN, INICIO, NUEVO_CLIENTE, NUEVO_PEDIDO, PRODUCTOS }

@Composable
fun AppPizzeria(
    pizzeriaViewModel: PizzeriaViewModel = viewModel()
) {
    val estado by pizzeriaViewModel.estado.observeAsState(EstadoPizzeria())
    var pantalla by rememberSaveable { mutableStateOf(Pantalla.LOGIN) }

    // parte en false para que el login entre con fade in al abrir la app
    var arranco by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { arranco = true }

    // sin sesion se vuelve al login
    if (estado.usuario == null && !estado.validando && pantalla != Pantalla.LOGIN) pantalla = Pantalla.LOGIN

    val volver = { if (estado.guardando == null) pantalla = Pantalla.INICIO }
    BackHandler(enabled = pantalla != Pantalla.INICIO && pantalla != Pantalla.LOGIN) { volver() }

    Box(modifier = Modifier.fillMaxSize()) {
        TransicionPantalla(visible = arranco && pantalla == Pantalla.LOGIN) {
            PantallaLogin(
                validando = estado.validando,
                errorLogin = estado.errorLogin,
                alIngresar = { usuario, clave ->
                    pizzeriaViewModel.ingresar(usuario, clave) { pantalla = Pantalla.INICIO }
                },
                alEditar = pizzeriaViewModel::limpiarErrorLogin
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.INICIO) {
            PantallaInicio(
                usuario = estado.usuario,
                clientes = estado.clientes,
                pedidos = estado.pedidos,
                resumen = estado.resumen,
                generandoResumen = estado.cargandoResumen,
                cargandoDatos = estado.cargandoDatos,
                alNuevoCliente = { pantalla = Pantalla.NUEVO_CLIENTE },
                alNuevoPedido = {
                    pizzeriaViewModel.cargarProductos()
                    pantalla = Pantalla.NUEVO_PEDIDO
                },
                alVerProductos = {
                    pizzeriaViewModel.cargarProductos()
                    pantalla = Pantalla.PRODUCTOS
                },
                alActualizarResumen = pizzeriaViewModel::generarResumen,
                alCerrarSesion = {
                    pizzeriaViewModel.cerrarSesion()
                    pantalla = Pantalla.LOGIN
                }
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.NUEVO_CLIENTE) {
            PantallaNuevoCliente(
                guardando = estado.guardando,
                alGuardar = { nombre, correo, telefono ->
                    pizzeriaViewModel.registrarCliente(nombre, correo, telefono) { pantalla = Pantalla.INICIO }
                },
                alVolver = volver
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.NUEVO_PEDIDO && estado.clientes.isNotEmpty()) {
            PantallaNuevoPedido(
                clientes = estado.clientes,
                menu = estado.productos,
                cargandoMenu = estado.cargandoProductos,
                guardando = estado.guardando,
                alGuardar = { cliente, productos ->
                    pizzeriaViewModel.agregarPedido(cliente, productos) { pantalla = Pantalla.INICIO }
                },
                alVolver = volver
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.PRODUCTOS) {
            PantallaProductos(
                productos = estado.productos,
                cargando = estado.cargandoProductos,
                alVolver = volver
            )
        }
    }
}
