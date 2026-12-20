package com.example.pizzeria.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.utilidades.intentar

class ClientesViewModel : BaseViewModel() {

    val clientes: LiveData<List<Cliente>> = pizzeria.clientesEnVivo.asLiveData()
    val pedidos: LiveData<List<Pedido>> = pizzeria.pedidosEnVivo.asLiveData()

    // se valida antes de mandar al servidor, el error vuelve al formulario al tiro
    fun guardarCliente(id: Int?, nombre: String, correo: String, telefono: String, direccion: String, preferencias: String, alTerminar: () -> Unit): String? {
        if (ocupado()) return null
        var cliente: Cliente? = null
        val error = intentar { cliente = pizzeria.validarCliente(nombre, correo, telefono, direccion, preferencias, id ?: 0) }
        val listo = cliente ?: return error
        if (id == null) {
            ejecutar("Guardando cliente...", "Cliente ${listo.nombre} registrado", alTerminar) { pizzeria.registrarCliente(listo) }
        } else {
            ejecutar("Actualizando cliente...", "Datos de ${listo.nombre} actualizados", alTerminar) { pizzeria.actualizarCliente(listo) }
        }
        return null
    }

    fun eliminarCliente(cliente: Cliente) {
        ejecutar("Eliminando cliente...", "Cliente ${cliente.nombre} eliminado") { pizzeria.eliminarCliente(cliente.id) }
    }
}
