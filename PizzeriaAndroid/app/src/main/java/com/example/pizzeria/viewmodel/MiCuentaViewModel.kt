package com.example.pizzeria.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.pizzeria.datos.Actividad
import com.example.pizzeria.datos.Cliente
import com.example.pizzeria.datos.Pedido
import com.example.pizzeria.datos.Producto
import com.example.pizzeria.datos.TipoActividad
import kotlinx.coroutines.flow.map

// lo que ve el cliente; el servidor ya le manda solo sus pedidos
class MiCuentaViewModel : BaseViewModel() {

    val pedidos: LiveData<List<Pedido>> = pizzeria.pedidosEnVivo.asLiveData()
    val cliente: LiveData<Cliente?> = pizzeria.clientesEnVivo.map { lista -> lista.firstOrNull { it.id == pizzeria.usuario?.clienteId } }.asLiveData()

    val avisos: LiveData<List<Actividad>> = pizzeria.actividadesEnVivo.map { lista ->
        val clienteId = pizzeria.usuario?.clienteId
        lista.filter { it.tipo == TipoActividad.AVISO && clienteId != null && it.clienteId == clienteId }.reversed()
    }.asLiveData()

    fun promociones(): List<Producto> = pizzeria.promociones()
}
