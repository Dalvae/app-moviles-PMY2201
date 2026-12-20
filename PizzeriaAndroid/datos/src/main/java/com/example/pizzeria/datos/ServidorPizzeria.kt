package com.example.pizzeria.datos

import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.SesionExpiradaException
import com.example.pizzeria.utilidades.formatearTelefono
import com.example.pizzeria.utilidades.hashClave
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.util.Base64
import kotlin.random.Random

data class Sesion(val token: String, val usuario: Usuario)

data class CodigoEnviado(val usuario: String, val correo: String, val codigo: String)

// hace de backend: tiene los datos y cada consulta se demora segun cuanto tiene que mandar
class ServidorPizzeria(private val conDemora: Boolean = true) {

    private class Cuenta(val usuario: String, val correo: String, val rol: Rol, val clienteId: Int?, var hash: String) {
        var fallidos = 0
        var bloqueadaHasta = 0L
    }

    private class Recuperacion(val codigo: String, val venceA: Long) {
        var intentos = 0
    }

    private val menu = Menu()
    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()
    private val cuentas = mutableMapOf<String, Cuenta>()
    private val sesiones = mutableMapOf<String, Cuenta>()
    private val recuperaciones = mutableMapOf<String, Recuperacion>()
    private var ultimoId = 0
    private var ultimoCliente = 0
    val repartidores = listOf(
        Repartidor("Matias Gonzalez", "+56 (9) 8765-4321", "Moto"),
        Repartidor("Camila Herrera", "+56 (9) 7123-9988", "Bicicleta"),
        Repartidor("Ignacio Pino", "+56 (9) 6650-1122", "Auto"),
    )

    init {
        val vale = Cliente("Valentina Rojas", "vale.rojas@gmail.com", formatearTelefono("955551234")!!, "Los Leones 1240, Providencia", "Sin cebolla", ++ultimoCliente)
        val benja = Cliente("Benjamin Soto", "benja.soto@duocuc.cl", formatearTelefono("944449876")!!, "Av. Vicuna Mackenna 4917, San Joaquin", "Masa delgada", ++ultimoCliente)
        val tomas = Cliente("Tomas Fuentes", "tomas.fuentes@gmail.com", formatearTelefono("226781234")!!, "Gran Avenida 5560, San Miguel", "", ++ultimoCliente)
        clientes.addAll(listOf(vale, benja, tomas))
        val entregado = EstadoPedido.ENTREGADO
        pedidos.add(Pedido(vale, listOf(menu.pepperoni, menu.pepperoni, menu.bebida), vale.direccion, LocalDate.of(2026, 11, 10), ++ultimoId, entregado, "Matias Gonzalez", Tamano.FAMILIAR))
        pedidos.add(Pedido(vale, listOf(menu.napolitana, menu.quesoExtra), vale.direccion, LocalDate.of(2026, 11, 10), ++ultimoId, entregado, "Camila Herrera", entrega = PreferenciaEntrega.LLAMAR))
        pedidos.add(Pedido(benja, listOf(menu.cuatroQuesos, menu.vegetariana), benja.direccion, LocalDate.of(2026, 11, 20), ++ultimoId, notas = "Masa delgada"))
        pedidos.add(Pedido(tomas, listOf(menu.pepperoni, menu.napolitana, menu.bebida, menu.bebida), tomas.direccion, LocalDate.of(2026, 11, 27), ++ultimoId, tamano = Tamano.PERSONAL))

        crearCuenta("admin", "admin@pizzeria.cl", Rol.ADMIN, null, "pizza123")
        crearCuenta("cajero", "cajero@pizzeria.cl", Rol.PERSONAL, null, "caja123")
        crearCuenta("vale", vale.correo, Rol.CLIENTE, vale.id, "vale123")
        crearCuenta("benja", benja.correo, Rol.CLIENTE, benja.id, "benja123")
    }

    private fun crearCuenta(usuario: String, correo: String, rol: Rol, clienteId: Int?, clave: String) {
        cuentas[usuario] = Cuenta(usuario, correo, rol, clienteId, hashClave(clave, usuario))
    }

    private suspend fun responder(registros: Int) {
        if (conDemora) delay(LATENCIA_BASE + registros * LATENCIA_POR_REGISTRO)
    }

    private fun revisarToken(token: String): Cuenta = sesiones[token] ?: throw SesionExpiradaException()

    private fun revisarPersonal(token: String): Cuenta {
        val cuenta = revisarToken(token)
        if (cuenta.rol == Rol.CLIENTE) throw DatoInvalidoException("Tu usuario no tiene permiso para esto")
        return cuenta
    }

    // devuelve un token que identifica la sesion
    suspend fun iniciarSesion(usuario: String, clave: String, ahora: Long = System.currentTimeMillis()): Sesion {
        responder(1)
        val cuenta = cuentas[usuario.lowercase()] ?: throw DatoInvalidoException("Usuario o clave incorrectos")
        if (ahora < cuenta.bloqueadaHasta) {
            val segundos = (cuenta.bloqueadaHasta - ahora) / 1000 + 1
            throw DatoInvalidoException("Cuenta bloqueada por intentos fallidos, espera $segundos s o recupera tu clave")
        }
        if (cuenta.hash != hashClave(clave, cuenta.usuario)) {
            cuenta.fallidos++
            if (cuenta.fallidos >= MAX_INTENTOS) {
                cuenta.fallidos = 0
                cuenta.bloqueadaHasta = ahora + TIEMPO_BLOQUEO
                throw DatoInvalidoException("Cuenta bloqueada por ${TIEMPO_BLOQUEO / 1000} s por intentos fallidos")
            }
            throw DatoInvalidoException("Usuario o clave incorrectos, te quedan ${MAX_INTENTOS - cuenta.fallidos} intentos")
        }
        cuenta.fallidos = 0
        val cabecera = """{"alg":"HS256","typ":"JWT"}"""
        val datos = """{"sub":"${cuenta.usuario}","rol":"${cuenta.rol}","iat":${ahora / 1000}}"""
        val token = base64(cabecera) + "." + base64(datos) + "." + base64("firma-${Random.nextInt(100000, 999999)}")
        sesiones[token] = cuenta
        return Sesion(token, Usuario(cuenta.usuario, cuenta.rol, cuenta.clienteId))
    }

    private fun base64(texto: String): String = Base64.getUrlEncoder().withoutPadding().encodeToString(texto.toByteArray())

    fun cerrarSesion(token: String) {
        sesiones.remove(token)
    }

    // en una app real el codigo llega al correo, aca lo devuelve para mostrarlo en una notificacion
    suspend fun solicitarCodigo(usuarioOCorreo: String, ahora: Long = System.currentTimeMillis()): CodigoEnviado {
        responder(1)
        val buscado = usuarioOCorreo.trim().lowercase()
        val cuenta = cuentas.values.find { it.usuario == buscado || it.correo == buscado }
            ?: throw DatoInvalidoException("No hay ninguna cuenta con ese usuario o correo")
        val codigo = Random.nextInt(100000, 999999).toString()
        recuperaciones[cuenta.usuario] = Recuperacion(codigo, ahora + VIGENCIA_CODIGO)
        return CodigoEnviado(cuenta.usuario, cuenta.correo, codigo)
    }

    suspend fun restablecerClave(usuario: String, codigo: String, nueva: String, ahora: Long = System.currentTimeMillis()) {
        responder(1)
        val cuenta = cuentas[usuario] ?: throw DatoInvalidoException("No hay ninguna cuenta con ese usuario")
        val recuperacion = recuperaciones[usuario] ?: throw DatoInvalidoException("Primero pide un codigo")
        if (ahora > recuperacion.venceA) {
            recuperaciones.remove(usuario)
            throw DatoInvalidoException("El codigo vencio, pide uno nuevo")
        }
        if (recuperacion.codigo != codigo.trim()) {
            recuperacion.intentos++
            if (recuperacion.intentos >= MAX_INTENTOS) {
                recuperaciones.remove(usuario)
                throw DatoInvalidoException("Demasiados intentos, pide un codigo nuevo")
            }
            throw DatoInvalidoException("El codigo no es correcto")
        }
        cuenta.hash = hashClave(nueva, cuenta.usuario)
        cuenta.fallidos = 0
        cuenta.bloqueadaHasta = 0
        recuperaciones.remove(usuario)
        // las sesiones abiertas con la clave anterior dejan de servir
        sesiones.entries.removeAll { it.value == cuenta }
    }

    suspend fun traerMenu(token: String): List<Producto> {
        revisarToken(token)
        responder(menu.todo.size)
        return menu.todo
    }

    suspend fun traerClientes(token: String): List<Cliente> {
        val cuenta = revisarToken(token)
        val lista = if (cuenta.rol == Rol.CLIENTE) clientes.filter { it.id == cuenta.clienteId } else clientes.toList()
        responder(lista.size)
        return lista
    }

    // para el content provider: lo que esta guardado, sin pasar por el login
    fun pedidosGuardados(): List<Pedido> = pedidos.toList()

    // el cliente solo ve sus pedidos
    suspend fun traerPedidos(token: String): List<Pedido> {
        val cuenta = revisarToken(token)
        val lista = if (cuenta.rol == Rol.CLIENTE) pedidos.filter { it.cliente.id == cuenta.clienteId } else pedidos.toList()
        responder(lista.sumOf { it.productos.size })
        return lista
    }

    suspend fun guardarCliente(token: String, cliente: Cliente): Cliente {
        revisarPersonal(token)
        responder(1)
        val guardado = cliente.copy(id = ++ultimoCliente)
        clientes.add(guardado)
        return guardado
    }

    suspend fun actualizarCliente(token: String, cliente: Cliente) {
        revisarPersonal(token)
        responder(1)
        val posicion = clientes.indexOfFirst { it.id == cliente.id }
        if (posicion < 0) throw DatoInvalidoException("El cliente ya no existe")
        clientes[posicion] = cliente
        pedidos.replaceAll { if (it.cliente.id == cliente.id) it.copy(cliente = cliente) else it }
    }

    suspend fun eliminarCliente(token: String, id: Int) {
        revisarPersonal(token)
        responder(1)
        if (pedidos.any { it.cliente.id == id && it.enCurso }) {
            throw DatoInvalidoException("El cliente tiene pedidos en curso, no se puede eliminar")
        }
        if (!clientes.removeAll { it.id == id }) throw DatoInvalidoException("El cliente ya no existe")
        cuentas.values.removeAll { it.clienteId == id }
    }

    suspend fun guardarPedido(token: String, pedido: Pedido): Pedido {
        revisarPersonal(token)
        responder(pedido.productos.size)
        val guardado = pedido.copy(id = ++ultimoId)
        pedidos.add(guardado)
        return guardado
    }

    suspend fun actualizarPedido(token: String, pedido: Pedido) {
        revisarPersonal(token)
        responder(1)
        val posicion = pedidos.indexOfFirst { it.id == pedido.id }
        if (posicion < 0) throw DatoInvalidoException("El pedido #${pedido.id} ya no existe")
        pedidos[posicion] = pedido
    }

    // lo usa el repartidor cuando llega, no pasa por la sesion de la app
    fun confirmarEntrega(id: Int): Pedido? {
        val posicion = pedidos.indexOfFirst { it.id == id }
        if (posicion < 0 || pedidos[posicion].estado != EstadoPedido.EN_CAMINO) return null
        pedidos[posicion] = pedidos[posicion].copy(estado = EstadoPedido.ENTREGADO)
        return pedidos[posicion]
    }

    suspend fun eliminarPedido(token: String, id: Int) {
        revisarPersonal(token)
        responder(1)
        if (!pedidos.removeAll { it.id == id }) throw DatoInvalidoException("El pedido #$id ya no existe")
    }

    suspend fun calcularResumen(token: String): Resumen {
        revisarPersonal(token)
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
        const val MAX_INTENTOS = 3
        const val TIEMPO_BLOQUEO = 30_000L
        const val VIGENCIA_CODIGO = 5 * 60_000L
    }
}
