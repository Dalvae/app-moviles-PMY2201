package com.example.pizzeria.datos

import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.cantidadValida
import com.example.pizzeria.utilidades.correoValido
import com.example.pizzeria.utilidades.formatearTelefono
import kotlinx.coroutines.delay
import java.time.LocalDate

class Pizzeria {
    val menu = Menu()
    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()

    fun clientes(): List<Cliente> = clientes.toList()

    fun pedidos(): List<Pedido> = pedidos.toList()

    fun registrarCliente(nombre: String, correo: String, telefono: String): Cliente {
        if (nombre.isBlank()) throw DatoInvalidoException("Falta el nombre")
        if (!correoValido(correo)) throw DatoInvalidoException("El correo no tiene formato nombre@dominio.com")
        val telefonoListo = formatearTelefono(telefono)
            ?: throw DatoInvalidoException("El telefono tiene que tener 9 numeros")

        val cliente = Cliente(nombre.trim(), correo.trim().lowercase(), telefonoListo)
        if (cliente in clientes) throw DatoInvalidoException("Ese cliente ya esta registrado")
        clientes.add(cliente)
        return cliente
    }

    fun agregarPedido(cliente: Cliente, productos: List<Producto>, fecha: LocalDate = LocalDate.now()): Pedido {
        if (productos.isEmpty()) throw DatoInvalidoException("El pedido no tiene productos")
        for ((producto, cantidad) in productos.groupingBy { it }.eachCount()) {
            if (!cantidadValida(cantidad)) throw DatoInvalidoException("Demasiadas ${producto.nombre}")
        }
        val pedido = Pedido(cliente, productos, fecha)
        pedidos.add(pedido)
        return pedido
    }

    // el delay es para simular que los datos vienen de un servidor
    suspend fun cargarDatosDePrueba() {
        delay(1500)
        if (clientes.isNotEmpty()) return
        val vale = registrarCliente("Valentina Rojas", "vale.rojas@gmail.com", "955551234")
        val benja = registrarCliente("Benjamin Soto", "benja.soto@duocuc.cl", "944449876")
        agregarPedido(vale, listOf(menu.pepperoni, menu.pepperoni, menu.bebida), LocalDate.of(2026, 11, 10))
        agregarPedido(vale, listOf(menu.napolitana, menu.quesoExtra), LocalDate.of(2026, 11, 10))
        agregarPedido(benja, listOf(menu.cuatroQuesos, menu.vegetariana), LocalDate.of(2026, 11, 20))
    }
}
