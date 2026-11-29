package com.example.pizzeria.datos

import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.formatearTelefono
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.util.Base64

// hace de backend: tiene los datos y cada consulta se demora segun cuanto tiene que mandar
class ServidorPizzeria {
    private val menu = Menu()
    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()
    private val usuarios = mapOf("admin" to "pizza123", "cajero" to "1234")
    private val sesiones = mutableSetOf<String>()

    init {
        val vale = Cliente("Valentina Rojas", "vale.rojas@gmail.com", formatearTelefono("955551234")!!)
        val benja = Cliente("Benjamin Soto", "benja.soto@duocuc.cl", formatearTelefono("944449876")!!)
        val tomas = Cliente("Tomas Fuentes", "tomas.fuentes@gmail.com", formatearTelefono("226781234")!!)
        clientes.addAll(listOf(vale, benja, tomas))
        pedidos.add(Pedido(vale, listOf(menu.pepperoni, menu.pepperoni, menu.bebida), LocalDate.of(2026, 11, 10)))
        pedidos.add(Pedido(vale, listOf(menu.napolitana, menu.quesoExtra), LocalDate.of(2026, 11, 10)))
        pedidos.add(Pedido(benja, listOf(menu.cuatroQuesos, menu.vegetariana), LocalDate.of(2026, 11, 20)))
        pedidos.add(Pedido(tomas, listOf(menu.pepperoni, menu.napolitana, menu.bebida, menu.bebida), LocalDate.of(2026, 11, 27)))
    }

    private suspend fun responder(registros: Int) {
        delay(LATENCIA_BASE + registros * LATENCIA_POR_REGISTRO)
    }

    private fun revisarToken(token: String) {
        if (token !in sesiones) throw DatoInvalidoException("La sesion expiro, vuelve a ingresar")
    }

    // devuelve un token parecido a un JWT (cabecera.datos.firma), o null si la clave esta mala
    suspend fun iniciarSesion(usuario: String, clave: String): String? {
        responder(1)
        if (usuarios[usuario.lowercase()] != clave) return null
        val cabecera = """{"alg":"HS256","typ":"JWT"}"""
        val datos = """{"sub":"${usuario.lowercase()}","iat":${System.currentTimeMillis() / 1000}}"""
        val token = base64(cabecera) + "." + base64(datos) + "." + base64("firma-${sesiones.size + 1}")
        sesiones.add(token)
        return token
    }

    private fun base64(texto: String): String = Base64.getUrlEncoder().withoutPadding().encodeToString(texto.toByteArray())

    fun cerrarSesion(token: String) {
        sesiones.remove(token)
    }

    suspend fun traerMenu(token: String): List<Producto> {
        revisarToken(token)
        responder(menu.todo.size)
        return menu.todo
    }

    suspend fun traerClientes(token: String): List<Cliente> {
        revisarToken(token)
        responder(clientes.size)
        return clientes.toList()
    }

    suspend fun traerPedidos(token: String): List<Pedido> {
        revisarToken(token)
        responder(pedidos.sumOf { it.productos.size })
        return pedidos.toList()
    }

    suspend fun guardarCliente(token: String, cliente: Cliente) {
        revisarToken(token)
        responder(1)
        clientes.add(cliente)
    }

    suspend fun guardarPedido(token: String, pedido: Pedido) {
        revisarToken(token)
        responder(pedido.productos.size)
        pedidos.add(pedido)
    }

    suspend fun calcularResumen(token: String): Resumen {
        revisarToken(token)
        responder(pedidos.sumOf { it.productos.size })
        val masPedido = pedidos.flatMap { it.productos }
            .groupingBy { it.nombre }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
        return Resumen(clientes.size, pedidos.size, pedidos.sumOf { it.total }, clientes.lastOrNull()?.nombre, masPedido)
    }

    companion object {
        const val LATENCIA_BASE = 300L
        const val LATENCIA_POR_REGISTRO = 100L
    }
}
