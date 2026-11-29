package com.example.pizzeria.datos

import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.cantidadValida
import com.example.pizzeria.utilidades.correoValido
import com.example.pizzeria.utilidades.formatearTelefono
import java.time.LocalDate

// valida antes de mandar al servidor y guarda en memoria lo que ya se trajo
class Pizzeria(private val servidor: ServidorPizzeria = ServidorPizzeria()) {
    private var token = ""
    private var menuEnMemoria: List<Producto>? = null
    private var clientes = listOf<Cliente>()
    private var pedidos = listOf<Pedido>()

    fun clientes(): List<Cliente> = clientes

    fun pedidos(): List<Pedido> = pedidos

    fun menuEnMemoria(): Boolean = menuEnMemoria != null

    suspend fun iniciarSesion(usuario: String, clave: String): Boolean {
        token = servidor.iniciarSesion(usuario.trim(), clave) ?: return false
        return true
    }

    fun cerrarSesion() {
        servidor.cerrarSesion(token)
        token = ""
        clientes = listOf()
        pedidos = listOf()
    }

    suspend fun cargarClientes() {
        clientes = servidor.traerClientes(token)
    }

    suspend fun cargarPedidos() {
        pedidos = servidor.traerPedidos(token)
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

    fun validarPedido(cliente: Cliente, productos: List<Producto>, fecha: LocalDate = LocalDate.now()): Pedido {
        if (productos.isEmpty()) throw DatoInvalidoException("El pedido no tiene productos")
        for ((producto, cantidad) in productos.groupingBy { it }.eachCount()) {
            if (!cantidadValida(cantidad)) throw DatoInvalidoException("Demasiadas ${producto.nombre}")
        }
        return Pedido(cliente, productos, fecha)
    }

    suspend fun registrarCliente(cliente: Cliente) {
        servidor.guardarCliente(token, cliente)
        clientes = clientes + cliente
    }

    suspend fun agregarPedido(pedido: Pedido) {
        servidor.guardarPedido(token, pedido)
        pedidos = pedidos + pedido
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
