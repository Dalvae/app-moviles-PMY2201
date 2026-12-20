package com.example.pizzeria.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.pizzeria.datos.Producto
import com.example.pizzeria.datos.Resumen
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class EstadoInicio(
    val cargandoDatos: String? = null,
    val resumen: Resumen? = null,
    val cargandoResumen: Boolean = false,
    val productos: List<Producto> = emptyList(),
    val cargandoProductos: Boolean = false
)

// carga inicial despues del login, resumen del dia y menu
class InicioViewModel : BaseViewModel() {

    private val _estado = MutableLiveData(EstadoInicio())
    val estado: LiveData<EstadoInicio> = _estado

    private var trabajoResumen: Job? = null
    private var trabajoCarga: Job? = null

    init {
        // el resumen se recalcula solo cuando cambian los pedidos o los clientes
        viewModelScope.launch { pizzeria.pedidosEnVivo.collect { generarResumen() } }
        viewModelScope.launch { pizzeria.clientesEnVivo.collect { generarResumen() } }
        viewModelScope.launch {
            pizzeria.usuarioEnVivo.collect { usuario ->
                if (usuario == null) {
                    trabajoCarga?.cancel()
                    trabajoResumen?.cancel()
                    _estado.value = EstadoInicio()
                }
            }
        }
    }

    private fun actual() = _estado.value ?: EstadoInicio()

    fun cargarDatos() {
        trabajoCarga = viewModelScope.launch {
            intentarEnServidor {
                _estado.value = actual().copy(cargandoDatos = "Cargando clientes...")
                pizzeria.cargarClientes()
                _estado.value = actual().copy(cargandoDatos = "Cargando pedidos...")
                pizzeria.cargarPedidos()
            }
            _estado.value = actual().copy(cargandoDatos = null)
        }
    }

    // cuando vuelve el wifi se traen de nuevo los pedidos del servidor
    fun sincronizar() {
        if (!pizzeria.haySesion()) return
        viewModelScope.launch {
            _estado.value = actual().copy(cargandoDatos = "Sincronizando pedidos...")
            intentarEnServidor { pizzeria.cargarPedidos() }
            _estado.value = actual().copy(cargandoDatos = null)
        }
    }

    // si ya habia uno calculandose se cancela
    fun generarResumen() {
        if (!pizzeria.esPersonal()) return
        trabajoResumen?.cancel()
        trabajoResumen = viewModelScope.launch {
            _estado.value = actual().copy(cargandoResumen = true)
            intentarEnServidor {
                val resumen = pizzeria.generarResumen()
                _estado.value = actual().copy(resumen = resumen)
            }
            _estado.value = actual().copy(cargandoResumen = false)
        }
    }

    fun cargarProductos() {
        if (actual().cargandoProductos) return
        viewModelScope.launch {
            if (!pizzeria.menuEnMemoria()) _estado.value = actual().copy(cargandoProductos = true)
            intentarEnServidor {
                val productos = pizzeria.cargarProductos()
                _estado.value = actual().copy(productos = productos)
            }
            _estado.value = actual().copy(cargandoProductos = false)
        }
    }
}
