package com.example.pizzeria

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.Pizzeria
import com.example.pizzeria.datos.Producto
import com.example.pizzeria.utilidades.intentar
import kotlinx.coroutines.launch

data class EstadoPizzeria(
    val clientes: List<Cliente> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val cargando: Boolean = false
)

class PizzeriaViewModel : ViewModel() {

    private val pizzeria = Pizzeria()

    private val _estado = MutableLiveData(EstadoPizzeria())
    val estado: LiveData<EstadoPizzeria> = _estado

    val menu: List<Producto> = pizzeria.menu.todo

    // cada vez que cambia algo se publica el estado de nuevo y la pantalla se redibuja sola
    private fun actualizar(cargando: Boolean = false) {
        _estado.value = EstadoPizzeria(pizzeria.clientes(), pizzeria.pedidos(), cargando)
    }

    fun registrarCliente(nombre: String, correo: String, telefono: String): String? {
        val error = intentar { pizzeria.registrarCliente(nombre, correo, telefono) }
        actualizar()
        return error
    }

    fun agregarPedido(cliente: Cliente, productos: List<Producto>): String? {
        val error = intentar { pizzeria.agregarPedido(cliente, productos) }
        actualizar()
        return error
    }

    fun cargarDatosDePrueba() {
        viewModelScope.launch {
            actualizar(cargando = true)
            pizzeria.cargarDatosDePrueba()
            actualizar()
        }
    }
}
