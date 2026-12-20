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
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.servicios.RedWifiReceiver
import com.example.pizzeria.ui.PantallaActividades
import com.example.pizzeria.ui.PantallaClientes
import com.example.pizzeria.ui.PantallaFormularioCliente
import com.example.pizzeria.ui.PantallaInicio
import com.example.pizzeria.ui.PantallaLogin
import com.example.pizzeria.ui.PantallaMiCuenta
import com.example.pizzeria.ui.PantallaProductos
import com.example.pizzeria.ui.PantallaRecuperarClave
import com.example.pizzeria.ui.TransicionPantalla
import com.example.pizzeria.ui.theme.PizzeriaTheme
import com.example.pizzeria.viewmodel.ActividadesViewModel
import com.example.pizzeria.viewmodel.ClientesViewModel
import com.example.pizzeria.viewmodel.EstadoInicio
import com.example.pizzeria.viewmodel.EstadoSesion
import com.example.pizzeria.viewmodel.InicioViewModel
import com.example.pizzeria.viewmodel.MiCuentaViewModel
import com.example.pizzeria.viewmodel.SesionViewModel

class MainActivity : ComponentActivity() {

    private val sesionViewModel: SesionViewModel by viewModels()
    private val inicioViewModel: InicioViewModel by viewModels()
    private val clientesViewModel: ClientesViewModel by viewModels()
    private val actividadesViewModel: ActividadesViewModel by viewModels()
    private val miCuentaViewModel: MiCuentaViewModel by viewModels()
    private val receptorWifi = RedWifiReceiver { inicioViewModel.sincronizar() }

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
                    sesion = sesionViewModel,
                    inicio = inicioViewModel,
                    clientesVm = clientesViewModel,
                    actividadesVm = actividadesViewModel,
                    miCuenta = miCuentaViewModel,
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
}

enum class Pantalla { LOGIN, RECUPERAR, INICIO, CLIENTES, FORMULARIO_CLIENTE, PRODUCTOS, ACTIVIDADES, MI_CUENTA }

@Composable
fun AppPizzeria(
    sesion: SesionViewModel,
    inicio: InicioViewModel,
    clientesVm: ClientesViewModel,
    actividadesVm: ActividadesViewModel,
    miCuenta: MiCuentaViewModel,
    abrirPedidos: (formulario: Boolean) -> Unit,
    abrirRepartidores: () -> Unit
) {
    val usuario by sesion.usuario.observeAsState()
    val estadoSesion by sesion.estado.observeAsState(EstadoSesion())
    val estadoInicio by inicio.estado.observeAsState(EstadoInicio())
    val clientes by clientesVm.clientes.observeAsState(emptyList())
    val pedidos by clientesVm.pedidos.observeAsState(emptyList())
    val guardandoCliente by clientesVm.guardando.observeAsState()
    val mensajeCliente by clientesVm.mensaje.observeAsState()
    val actividades by actividadesVm.actividades.observeAsState(emptyList())

    var pantalla by rememberSaveable { mutableStateOf(Pantalla.LOGIN) }
    var clienteEditado by remember { mutableStateOf<Cliente?>(null) }

    // parte en false para que el login entre con fade in al abrir la app
    var arranco by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { arranco = true }

    // sin sesion se vuelve al login (tambien si expiro)
    if (usuario == null && !estadoSesion.validando && pantalla != Pantalla.LOGIN && pantalla != Pantalla.RECUPERAR) pantalla = Pantalla.LOGIN

    val volver = {
        if (guardandoCliente == null) {
            pantalla = when (pantalla) {
                Pantalla.FORMULARIO_CLIENTE -> Pantalla.CLIENTES
                Pantalla.RECUPERAR -> Pantalla.LOGIN
                else -> Pantalla.INICIO
            }
        }
    }
    BackHandler(enabled = pantalla != Pantalla.INICIO && pantalla != Pantalla.LOGIN && pantalla != Pantalla.MI_CUENTA) {
        if (pantalla == Pantalla.RECUPERAR) sesion.cancelarRecuperacion()
        volver()
    }
    val cerrarSesion = {
        sesion.cerrarSesion()
        pantalla = Pantalla.LOGIN
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TransicionPantalla(visible = arranco && pantalla == Pantalla.LOGIN) {
            PantallaLogin(
                validando = estadoSesion.validando,
                errorLogin = estadoSesion.errorLogin,
                avisoLogin = estadoSesion.avisoLogin,
                alIngresar = { nombre, clave ->
                    sesion.ingresar(nombre, clave) {
                        pantalla = if (it.esPersonal) Pantalla.INICIO else Pantalla.MI_CUENTA
                        inicio.cargarDatos()
                    }
                },
                alEditar = sesion::limpiarErrorLogin,
                alRecuperar = {
                    sesion.limpiarErrorLogin()
                    pantalla = Pantalla.RECUPERAR
                }
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.RECUPERAR) {
            PantallaRecuperarClave(
                recuperando = estadoSesion.recuperando,
                correoEnviado = estadoSesion.correoRecuperacion,
                error = estadoSesion.errorRecuperacion,
                alPedirCodigo = sesion::pedirCodigo,
                alCambiarClave = { codigo, nueva, confirmacion ->
                    sesion.restablecerClave(codigo, nueva, confirmacion) { pantalla = Pantalla.LOGIN }
                },
                alVolver = {
                    sesion.cancelarRecuperacion()
                    pantalla = Pantalla.LOGIN
                }
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.INICIO) {
            PantallaInicio(
                usuario = usuario?.let { "${it.nombre} (${it.rol.texto.lowercase()})" },
                resumen = estadoInicio.resumen,
                generandoResumen = estadoInicio.cargandoResumen,
                cargandoDatos = estadoInicio.cargandoDatos,
                alVerPedidos = { abrirPedidos(false) },
                alVerClientes = { pantalla = Pantalla.CLIENTES },
                alVerRepartidores = abrirRepartidores,
                alVerActividades = { pantalla = Pantalla.ACTIVIDADES },
                alNuevoCliente = {
                    clienteEditado = null
                    pantalla = Pantalla.FORMULARIO_CLIENTE
                },
                alNuevoPedido = { abrirPedidos(true) },
                alVerProductos = {
                    inicio.cargarProductos()
                    pantalla = Pantalla.PRODUCTOS
                },
                alActualizarResumen = inicio::generarResumen,
                alCerrarSesion = cerrarSesion
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.CLIENTES) {
            PantallaClientes(
                clientes = clientes,
                pedidos = pedidos,
                guardando = guardandoCliente,
                mensaje = mensajeCliente,
                alNuevoCliente = {
                    clienteEditado = null
                    pantalla = Pantalla.FORMULARIO_CLIENTE
                },
                alEditar = {
                    clienteEditado = it
                    pantalla = Pantalla.FORMULARIO_CLIENTE
                },
                alEliminar = clientesVm::eliminarCliente,
                alMostrarMensaje = clientesVm::limpiarMensaje,
                alVolver = volver
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.FORMULARIO_CLIENTE) {
            // key para que el formulario parta de cero al cambiar de cliente
            key(clienteEditado?.id) {
                PantallaFormularioCliente(
                    cliente = clienteEditado,
                    guardando = guardandoCliente,
                    alGuardar = { nombre, correo, telefono, direccion, preferencias ->
                        clientesVm.guardarCliente(clienteEditado?.id, nombre, correo, telefono, direccion, preferencias) {
                            pantalla = Pantalla.CLIENTES
                        }
                    },
                    alVolver = volver
                )
            }
        }

        TransicionPantalla(visible = pantalla == Pantalla.PRODUCTOS) {
            PantallaProductos(
                productos = estadoInicio.productos,
                cargando = estadoInicio.cargandoProductos,
                alVolver = volver
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.ACTIVIDADES) {
            PantallaActividades(
                actividades = actividades,
                alAgregarNota = actividadesVm::agregarNota,
                alEditarNota = actividadesVm::editarNota,
                alVolver = volver
            )
        }

        TransicionPantalla(visible = pantalla == Pantalla.MI_CUENTA) {
            val misPedidos by miCuenta.pedidos.observeAsState(emptyList())
            val yo by miCuenta.cliente.observeAsState()
            val avisos by miCuenta.avisos.observeAsState(emptyList())
            PantallaMiCuenta(
                nombre = yo?.nombre ?: usuario?.nombre ?: "",
                pedidos = misPedidos,
                promociones = miCuenta.promociones(),
                avisos = avisos,
                cargando = estadoInicio.cargandoDatos,
                alCerrarSesion = cerrarSesion
            )
        }
    }
}
