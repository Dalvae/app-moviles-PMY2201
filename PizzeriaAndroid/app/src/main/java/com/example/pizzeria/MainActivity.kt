package com.example.pizzeria

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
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
import androidx.core.content.ContextCompat
import com.example.pizzeria.ui.PantallaClientes
import com.example.pizzeria.ui.PantallaInicio
import com.example.pizzeria.ui.PantallaLogin
import com.example.pizzeria.ui.PantallaNuevoCliente
import com.example.pizzeria.ui.PantallaProductos
import com.example.pizzeria.ui.TransicionPantalla
import com.example.pizzeria.ui.theme.PizzeriaTheme

class MainActivity : ComponentActivity() {

    private val pizzeriaViewModel: PizzeriaViewModel by viewModels()
    private val receptorWifi = RedWifiReceiver { pizzeriaViewModel.sincronizar() }

    private val pedirPermisoNotificaciones = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // desde android 13 hay que pedir permiso para mostrar los avisos del pedido
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            PizzeriaTheme {
                AppPizzeria(
                    pizzeriaViewModel = pizzeriaViewModel,
                    abrirPedidos = { formulario ->
                        val intent = Intent(this, PedidosActivity::class.java)
                        intent.putExtra(PedidosActivity.EXTRA_FORMULARIO, formulario)
                        startActivity(intent)
                    },
                    abrirRepartidores = { startActivity(Intent(this, RepartidoresActivity::class.java)) }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filtro = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        ContextCompat.registerReceiver(this, receptorWifi, filtro, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onStop() {
        unregisterReceiver(receptorWifi)
        super.onStop()
    }

    // al volver de pedidos o repartidores el resumen puede haber cambiado
    override fun onRestart() {
        super.onRestart()
        pizzeriaViewModel.generarResumen()
    }
}

enum class Pantalla { LOGIN, INICIO, CLIENTES, NUEVO_CLIENTE, PRODUCTOS }

@Composable
fun AppPizzeria(
    pizzeriaViewModel: PizzeriaViewModel,
    abrirPedidos: (formulario: Boolean) -> Unit,
    abrirRepartidores: () -> Unit
) {
    val estado by pizzeriaViewModel.estado.observeAsState(EstadoPizzeria())
    var pantalla by rememberSaveable { mutableStateOf(Pantalla.LOGIN) }

    // parte en false para que el login entre con fade in al abrir la app
    var arranco by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { arranco = true }

    // sin sesion se vuelve al login
    if (estado.usuario == null && !estado.validando && pantalla != Pantalla.LOGIN) pantalla = Pantalla.LOGIN

    val volver = {
        if (estado.guardando == null) pantalla = if (pantalla == Pantalla.NUEVO_CLIENTE) Pantalla.CLIENTES else Pantalla.INICIO
    }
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
                resumen = estado.resumen,
                generandoResumen = estado.cargandoResumen,
                cargandoDatos = estado.cargandoDatos,
                alVerPedidos = { abrirPedidos(false) },
                alVerClientes = { pantalla = Pantalla.CLIENTES },
                alVerRepartidores = abrirRepartidores,
                alNuevoCliente = { pantalla = Pantalla.NUEVO_CLIENTE },
                alNuevoPedido = { abrirPedidos(true) },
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

        TransicionPantalla(visible = pantalla == Pantalla.CLIENTES) {
            PantallaClientes(
                clientes = estado.clientes,
                alNuevoCliente = { pantalla = Pantalla.NUEVO_CLIENTE },
                alVolver = volver
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.NUEVO_CLIENTE) {
            PantallaNuevoCliente(
                guardando = estado.guardando,
                alGuardar = { nombre, correo, telefono ->
                    pizzeriaViewModel.registrarCliente(nombre, correo, telefono) { pantalla = Pantalla.CLIENTES }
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
