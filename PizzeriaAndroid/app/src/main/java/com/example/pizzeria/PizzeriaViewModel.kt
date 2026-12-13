package com.example.pizzeria

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.EstadoPedido
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.PizzeriaCompartida
import com.example.pizzeria.datos.Producto
import com.example.pizzeria.datos.Resumen
import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.intentar
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// todo el estado de la app va aca
data class EstadoPizzeria(
    val usuario: String? = null,
    val validando: Boolean = false,
    val errorLogin: String? = null,
    val clientes: List<Cliente> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val resumen: Resumen? = null,
    val productos: List<Producto> = emptyList(),
    val cargandoDatos: String? = null,
    val cargandoResumen: Boolean = false,
    val cargandoProductos: Boolean = false,
    val guardando: String? = null
)

class PizzeriaViewModel : ViewModel() {

    private val pizzeria = PizzeriaCompartida.pizzeria

    private val _estado = MutableLiveData(EstadoPizzeria(clientes = pizzeria.clientes(), pedidos = pizzeria.pedidos()))
    val estado: LiveData<EstadoPizzeria> = _estado

    private var trabajoResumen: Job? = null
    private var trabajoSesion: Job? = null
    private var trabajoGuardado: Job? = null

    init {
        viewModelScope.launch {
            pizzeria.pedidosEnVivo.collect { _estado.value = actual().copy(pedidos = it) }
        }
    }

    private fun actual() = _estado.value ?: EstadoPizzeria()

    private fun actualizarListas() {
        _estado.value = actual().copy(clientes = pizzeria.clientes(), pedidos = pizzeria.pedidos())
    }

    fun ingresar(usuario: String, clave: String, alEntrar: () -> Unit) {
        if (actual().validando) return
        trabajoSesion = viewModelScope.launch {
            _estado.value = actual().copy(validando = true, errorLogin = null)
            if (pizzeria.iniciarSesion(usuario, clave)) {
                _estado.value = actual().copy(validando = false, usuario = usuario.trim())
                alEntrar()
                cargarDatos()
            } else {
                _estado.value = actual().copy(validando = false, errorLogin = "Usuario o clave incorrectos")
            }
        }
    }

    fun limpiarErrorLogin() {
        if (actual().errorLogin != null) _estado.value = actual().copy(errorLogin = null)
    }

    fun cerrarSesion() {
        trabajoSesion?.cancel()
        trabajoResumen?.cancel()
        trabajoGuardado?.cancel()
        pizzeria.cerrarSesion()
        _estado.value = EstadoPizzeria()
    }

    private suspend fun cargarDatos() {
        _estado.value = actual().copy(cargandoDatos = "Cargando clientes...")
        pizzeria.cargarClientes()
        actualizarListas()
        _estado.value = actual().copy(cargandoDatos = "Cargando pedidos...")
        pizzeria.cargarPedidos()
        actualizarListas()
        _estado.value = actual().copy(cargandoDatos = null)
        generarResumen()
    }

    // se valida antes de mandar al servidor
    fun registrarCliente(nombre: String, correo: String, telefono: String, alTerminar: () -> Unit): String? {
        if (actual().guardando != null) return null
        var cliente: Cliente? = null
        val error = intentar { cliente = pizzeria.validarCliente(nombre, correo, telefono) }
        val nuevo = cliente ?: return error
        trabajoGuardado = viewModelScope.launch {
            _estado.value = actual().copy(guardando = "Guardando cliente...")
            pizzeria.registrarCliente(nuevo)
            _estado.value = actual().copy(guardando = null)
            actualizarListas()
            alTerminar()
            generarResumen()
        }
        return null
    }

    fun agregarPedido(cliente: Cliente, productos: List<Producto>, direccion: String, alTerminar: () -> Unit): String? {
        if (actual().guardando != null) return null
        var pedido: Pedido? = null
        val error = intentar { pedido = pizzeria.validarPedido(cliente, productos, direccion) }
        val nuevo = pedido ?: return error
        trabajoGuardado = viewModelScope.launch {
            _estado.value = actual().copy(guardando = "Enviando pedido...")
            val errorServidor = intentarEnServidor { pizzeria.agregarPedido(nuevo) }
            _estado.value = actual().copy(guardando = null)
            if (errorServidor != null) return@launch sesionExpirada(errorServidor)
            alTerminar()
        }
        return null
    }

    fun cambiarEstado(id: Int, estado: EstadoPedido, alTerminar: (Pedido) -> Unit = {}) {
        if (actual().guardando != null) return
        viewModelScope.launch {
            _estado.value = actual().copy(guardando = "Actualizando pedido #$id...")
            var actualizado: Pedido? = null
            val error = intentarEnServidor { actualizado = pizzeria.cambiarEstado(id, estado) }
            _estado.value = actual().copy(guardando = null)
            if (error != null) return@launch sesionExpirada(error)
            actualizado?.let(alTerminar)
        }
    }

    // cuando vuelve el wifi se traen de nuevo los pedidos del servidor
    fun sincronizar() {
        if (!pizzeria.haySesion()) return
        viewModelScope.launch {
            _estado.value = actual().copy(cargandoDatos = "Sincronizando pedidos...")
            val error = intentarEnServidor { pizzeria.cargarPedidos() }
            _estado.value = actual().copy(cargandoDatos = null)
            if (error != null) return@launch sesionExpirada(error)
            generarResumen()
        }
    }

    // si ya habia uno calculandose se cancela
    fun generarResumen() {
        if (!pizzeria.haySesion()) return
        trabajoResumen?.cancel()
        trabajoResumen = viewModelScope.launch {
            _estado.value = actual().copy(cargandoResumen = true)
            val error = intentarEnServidor {
                val resumen = pizzeria.generarResumen()
                _estado.value = actual().copy(resumen = resumen, cargandoResumen = false)
            }
            if (error != null) sesionExpirada(error)
        }
    }

    fun cargarProductos() {
        if (actual().cargandoProductos) return
        if (pizzeria.menuEnMemoria()) {
            viewModelScope.launch { _estado.value = actual().copy(productos = pizzeria.cargarProductos()) }
            return
        }
        viewModelScope.launch {
            _estado.value = actual().copy(cargandoProductos = true)
            val error = intentarEnServidor {
                val productos = pizzeria.cargarProductos()
                _estado.value = actual().copy(productos = productos, cargandoProductos = false)
            }
            if (error != null) sesionExpirada(error)
        }
    }

    private suspend fun intentarEnServidor(bloque: suspend () -> Unit): String? {
        try {
            bloque()
            return null
        } catch (e: DatoInvalidoException) {
            return e.message
        }
    }

    private fun sesionExpirada(mensaje: String) {
        cerrarSesion()
        _estado.value = actual().copy(errorLogin = mensaje)
    }
}
