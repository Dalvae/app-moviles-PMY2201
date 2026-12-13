package com.example.pizzeria.datos

import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.cantidadValida
import com.example.pizzeria.utilidades.correoValido
import com.example.pizzeria.utilidades.errorDireccion
import com.example.pizzeria.utilidades.formatearTelefono
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

// una sola pizzeria para todas las activities, el servicio y el content provider
object PizzeriaCompartida {
    val pizzeria = Pizzeria()
}

// valida antes de mandar al servidor y guarda en memoria lo que ya se trajo
class Pizzeria(private val servidor: ServidorPizzeria = ServidorPizzeria()) {
    private var token = ""
    private var menuEnMemoria: List<Producto>? = null
    private var clientes = listOf<Cliente>()

    // los pedidos cambian desde varias partes (el servicio los marca entregados), asi todos ven lo mismo
    private val _pedidos = MutableStateFlow(listOf<Pedido>())
    val pedidosEnVivo: StateFlow<List<Pedido>> = _pedidos

    fun clientes(): List<Cliente> = clientes

    fun pedidos(): List<Pedido> = _pedidos.value

    fun pedido(id: Int): Pedido? = _pedidos.value.find { it.id == id }

    fun repartidores(): List<Repartidor> = servidor.repartidores

    fun pedidosGuardados(): List<Pedido> = servidor.pedidosGuardados()

    fun haySesion(): Boolean = token.isNotEmpty()

    fun menuEnMemoria(): Boolean = menuEnMemoria != null

    suspend fun iniciarSesion(usuario: String, clave: String): Boolean {
        token = servidor.iniciarSesion(usuario.trim(), clave) ?: return false
        return true
    }

    fun cerrarSesion() {
        servidor.cerrarSesion(token)
        token = ""
        clientes = listOf()
        _pedidos.value = listOf()
    }

    suspend fun cargarClientes() {
        clientes = servidor.traerClientes(token)
    }

    suspend fun cargarPedidos() {
        _pedidos.value = servidor.traerPedidos(token)
    }

    fun validarCliente(nombre: String, correo: String, telefono: String): Cliente {
        if (nombre.isBlank()) throw DatoInvalidoException("Falta el nombre")
        if (!correoValido(correo)) throw DatoInvalidoException("El correo no tiene formato nombre@dominio.com")
        val telefonoListo = formatearTelefono(telefono)
            ?: throw DatoInvalidoException("El telefono tiene que tener 9 numeros")

        val cliente = Cliente(nombre.trim(), correo.trim().lowercase(), telefonoListo)
        if (cliente in clientes) throw DatoInvalidoException("Ese cliente ya esta registrado")
        return cliente
    }

    fun validarPedido(cliente: Cliente, productos: List<Producto>, direccion: String, fecha: LocalDate = LocalDate.now()): Pedido {
        errorDireccion(direccion)?.let { throw DatoInvalidoException(it) }
        if (productos.isEmpty()) throw DatoInvalidoException("El pedido no tiene productos")
        for ((producto, cantidad) in productos.groupingBy { it }.eachCount()) {
            if (!cantidadValida(cantidad)) throw DatoInvalidoException("Demasiadas ${producto.nombre}")
        }
        return Pedido(cliente, productos, direccion.trim(), fecha)
    }

    suspend fun registrarCliente(cliente: Cliente) {
        servidor.guardarCliente(token, cliente)
        clientes = clientes + cliente
    }

    suspend fun agregarPedido(pedido: Pedido) {
        val guardado = servidor.guardarPedido(token, pedido)
        _pedidos.value = _pedidos.value + guardado
    }

    // al despachar se le da al repartidor que tenga menos pedidos en camino
    suspend fun cambiarEstado(id: Int, estado: EstadoPedido): Pedido? {
        val pedido = pedido(id) ?: return null
        var repartidor = pedido.repartidor
        if (estado == EstadoPedido.EN_CAMINO) {
            val enCamino = _pedidos.value.filter { it.estado == EstadoPedido.EN_CAMINO }
            repartidor = servidor.repartidores.minBy { r -> enCamino.count { it.repartidor == r.nombre } }.nombre
        }
        val actualizado = pedido.copy(estado = estado, repartidor = repartidor)
        servidor.actualizarPedido(token, actualizado)
        _pedidos.value = _pedidos.value.map { if (it.id == id) actualizado else it }
        return actualizado
    }

    // la primera vez va al servidor, despues sale de memoria al tiro
    suspend fun cargarProductos(): List<Producto> {
        menuEnMemoria?.let { return it }
        val productos = servidor.traerMenu(token)
        menuEnMemoria = productos
        return productos
    }

    suspend fun generarResumen(): Resumen = servidor.calcularResumen(token)
}
