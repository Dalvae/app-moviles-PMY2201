package com.example.pizzeria.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.pizzeria.datos.Actividad
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.EstadoPedido
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.PreferenciaEntrega
import com.example.pizzeria.datos.Producto
import com.example.pizzeria.datos.Repartidor
import com.example.pizzeria.datos.Tamano
import com.example.pizzeria.utilidades.intentar
import kotlinx.coroutines.launch

// pedidos, su formulario y la coordinacion con los repartidores
class PedidosViewModel : BaseViewModel() {

    val pedidos: LiveData<List<Pedido>> = pizzeria.pedidosEnVivo.asLiveData()
    val clientes: LiveData<List<Cliente>> = pizzeria.clientesEnVivo.asLiveData()
    val actividades: LiveData<List<Actividad>> = pizzeria.actividadesEnVivo.asLiveData()

    private val _menu = MutableLiveData<List<Producto>>(emptyList())
    val menu: LiveData<List<Producto>> = _menu
    private val _cargandoMenu = MutableLiveData(false)
    val cargandoMenu: LiveData<Boolean> = _cargandoMenu

    fun repartidores(): List<Repartidor> = pizzeria.repartidores()

    fun cargarMenu() {
        viewModelScope.launch {
            _cargandoMenu.value = !pizzeria.menuEnMemoria()
            intentarEnServidor { _menu.value = pizzeria.cargarProductos() }
            _cargandoMenu.value = false
        }
    }

    fun guardarPedido(
        id: Int?,
        cliente: Cliente,
        productos: List<Producto>,
        direccion: String,
        tamano: Tamano,
        entrega: PreferenciaEntrega,
        notas: String,
        alTerminar: () -> Unit
    ): String? {
        if (ocupado()) return null
        var pedido: Pedido? = null
        val error = intentar { pedido = pizzeria.validarPedido(cliente, productos, direccion, tamano, entrega, notas) }
        val listo = pedido ?: return error
        if (id == null) {
            ejecutar("Enviando pedido...", "Pedido registrado", alTerminar) { pizzeria.agregarPedido(listo) }
        } else {
            ejecutar("Actualizando pedido #$id...", "Pedido #$id actualizado", alTerminar) { pizzeria.modificarPedido(id, listo) }
        }
        return null
    }

    fun eliminarPedido(pedido: Pedido) {
        ejecutar("Eliminando pedido #${pedido.id}...", "Pedido #${pedido.id} eliminado") { pizzeria.eliminarPedido(pedido.id) }
    }

    fun cambiarEstado(id: Int, estado: EstadoPedido, alTerminar: (Pedido) -> Unit = {}) {
        var actualizado: Pedido? = null
        ejecutar("Actualizando pedido #$id...", "Pedido #$id ${estado.texto.lowercase()}", { actualizado?.let(alTerminar) }) {
            actualizado = pizzeria.cambiarEstado(id, estado)
        }
    }

    fun asignarRepartidor(id: Int, repartidor: String) {
        ejecutar("Asignando repartidor...", "Pedido #$id asignado a $repartidor") { pizzeria.asignarRepartidor(id, repartidor) }
    }
}
