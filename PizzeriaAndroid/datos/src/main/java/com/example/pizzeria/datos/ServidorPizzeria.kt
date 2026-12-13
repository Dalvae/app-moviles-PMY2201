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
    private var ultimoId = 0
    val repartidores = listOf(
        Repartidor("Matias Gonzalez", "+56 (9) 8765-4321", "Moto"),
        Repartidor("Camila Herrera", "+56 (9) 7123-9988", "Bicicleta"),
        Repartidor("Ignacio Pino", "+56 (9) 6650-1122", "Auto"),
    )

    init {
        val vale = Cliente("Valentina Rojas", "vale.rojas@gmail.com", formatearTelefono("955551234")!!)
        val benja = Cliente("Benjamin Soto", "benja.soto@duocuc.cl", formatearTelefono("944449876")!!)
        val tomas = Cliente("Tomas Fuentes", "tomas.fuentes@gmail.com", formatearTelefono("226781234")!!)
        clientes.addAll(listOf(vale, benja, tomas))
        val entregado = EstadoPedido.ENTREGADO
        pedidos.add(Pedido(vale, listOf(menu.pepperoni, menu.pepperoni, menu.bebida), "Los Leones 1240, Providencia", LocalDate.of(2026, 11, 10), ++ultimoId, entregado, "Matias Gonzalez"))
        pedidos.add(Pedido(vale, listOf(menu.napolitana, menu.quesoExtra), "Los Leones 1240, Providencia", LocalDate.of(2026, 11, 10), ++ultimoId, entregado, "Camila Herrera"))
        pedidos.add(Pedido(benja, listOf(menu.cuatroQuesos, menu.vegetariana), "Av. Vicuna Mackenna 4917, San Joaquin", LocalDate.of(2026, 11, 20), ++ultimoId))
        pedidos.add(Pedido(tomas, listOf(menu.pepperoni, menu.napolitana, menu.bebida, menu.bebida), "Gran Avenida 5560, San Miguel", LocalDate.of(2026, 11, 27), ++ultimoId))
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

    // para el content provider: lo que esta guardado, sin pasar por el login
    fun pedidosGuardados(): List<Pedido> = pedidos.toList()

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

    suspend fun guardarPedido(token: String, pedido: Pedido): Pedido {
        revisarToken(token)
        responder(pedido.productos.size)
        val guardado = pedido.copy(id = ++ultimoId)
        pedidos.add(guardado)
        return guardado
    }

    suspend fun actualizarPedido(token: String, pedido: Pedido) {
        revisarToken(token)
        responder(1)
        val posicion = pedidos.indexOfFirst { it.id == pedido.id }
        if (posicion >= 0) pedidos[posicion] = pedido
    }

    suspend fun calcularResumen(token: String): Resumen {
        revisarToken(token)
        responder(pedidos.sumOf { it.productos.size })
        val vendidos = pedidos.filter { it.estado != EstadoPedido.CANCELADO }
        val masPedido = vendidos.flatMap { it.productos }
            .groupingBy { it.nombre }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
        return Resumen(clientes.size, vendidos.size, vendidos.sumOf { it.total }, clientes.lastOrNull()?.nombre, masPedido)
    }

    companion object {
        const val LATENCIA_BASE = 300L
        const val LATENCIA_POR_REGISTRO = 100L
    }
}
