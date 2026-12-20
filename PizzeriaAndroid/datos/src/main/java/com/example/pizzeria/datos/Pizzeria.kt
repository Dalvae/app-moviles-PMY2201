package com.example.pizzeria.datos

import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.cantidadValida
import com.example.pizzeria.utilidades.errorCorreo
import com.example.pizzeria.utilidades.errorNombre
import com.example.pizzeria.utilidades.errorTelefono
import com.example.pizzeria.utilidades.errorClave
import com.example.pizzeria.utilidades.errorDireccion
import com.example.pizzeria.utilidades.formatearTelefono
import com.example.pizzeria.utilidades.ocultarCorreo
import com.example.pizzeria.utilidades.pesos
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

const val TIEMPO_ENTREGA = 120_000L // lo que se demora el repartidor en la simulacion, alcanza para entrar como cliente y verlo
const val AVISO_PROXIMO = 90_000L // a los 90 s se avisa que esta por llegar
const val LIMITE_PREPARACION = 60_000L // si pasa mas de esto en preparacion se le recuerda al personal
const val PEDIDOS_PARA_PROMO = 3

// una sola pizzeria para todas las activities, el servicio y el content provider
object PizzeriaCompartida {
    val pizzeria = Pizzeria()
}

// valida antes de mandar al servidor, guarda en memoria lo que ya se trajo y lleva el registro de actividades
class Pizzeria(private val servidor: ServidorPizzeria = ServidorPizzeria()) {
    private var token = ""
    private var menuEnMemoria: List<Producto>? = null

    // si la sesion se cerro sola (expiro), el login muestra por que
    var motivoCierre: String? = null
        private set

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuarioEnVivo: StateFlow<Usuario?> = _usuario
    val usuario: Usuario? get() = _usuario.value

    private val _clientes = MutableStateFlow(listOf<Cliente>())
    val clientesEnVivo: StateFlow<List<Cliente>> = _clientes
    private var clientes: List<Cliente>
        get() = _clientes.value
        set(valor) {
            _clientes.value = valor
        }
    private val recordados = mutableSetOf<Int>()
    private var ultimaActividad = 0

    // los pedidos cambian desde varias partes (el servicio los marca entregados), asi todos ven lo mismo
    private val _pedidos = MutableStateFlow(listOf<Pedido>())
    val pedidosEnVivo: StateFlow<List<Pedido>> = _pedidos

    private val _actividades = MutableStateFlow(listOf<Actividad>())
    val actividadesEnVivo: StateFlow<List<Actividad>> = _actividades

    private val _avisos = MutableSharedFlow<Aviso>(extraBufferCapacity = 20)
    val avisos: SharedFlow<Aviso> = _avisos

    fun clientes(): List<Cliente> = clientes

    fun pedidos(): List<Pedido> = _pedidos.value

    fun actividades(): List<Actividad> = _actividades.value

    fun pedido(id: Int): Pedido? = _pedidos.value.find { it.id == id }

    fun repartidores(): List<Repartidor> = servidor.repartidores

    fun pedidosGuardados(): List<Pedido> = servidor.pedidosGuardados()

    fun promociones(): List<Producto> = Menu().promociones

    fun haySesion(): Boolean = token.isNotEmpty()

    fun esPersonal(): Boolean = usuario?.esPersonal == true

    fun menuEnMemoria(): Boolean = menuEnMemoria != null

    fun registrar(tipo: TipoActividad, descripcion: String, pedidoId: Int? = null, clienteId: Int? = null, quien: String? = null) {
        val actividad = Actividad(++ultimaActividad, tipo, descripcion, quien ?: usuario?.nombre ?: "sistema", pedidoId = pedidoId, clienteId = clienteId)
        _actividades.value = _actividades.value + actividad
    }

    private fun avisar(aviso: Aviso) {
        _avisos.tryEmit(aviso)
        registrar(TipoActividad.AVISO, "${aviso.titulo}: ${aviso.texto}", aviso.pedidoId, aviso.clienteId, "sistema")
    }

    suspend fun iniciarSesion(nombre: String, clave: String): Usuario {
        val sesion = try {
            servidor.iniciarSesion(nombre.trim(), clave)
        } catch (e: DatoInvalidoException) {
            registrar(TipoActividad.SESION, "Ingreso fallido con el usuario '${nombre.trim()}': ${e.message}")
            throw e
        }
        token = sesion.token
        motivoCierre = null
        _usuario.value = sesion.usuario
        registrar(TipoActividad.SESION, "Ingreso como ${sesion.usuario.rol.texto.lowercase()}")
        val promos = promociones()
        if (sesion.usuario.rol == Rol.CLIENTE && promos.isNotEmpty()) {
            val texto = promos.joinToString { "${it.nombre} -${it.descuento}%" }
            avisar(Aviso(TipoAviso.PROMOCION, "Promociones de hoy", texto, clienteId = sesion.usuario.clienteId))
        }
        return sesion.usuario
    }

    fun cerrarSesion(motivo: String? = null) {
        if (haySesion()) registrar(TipoActividad.SESION, motivo ?: "Cerro sesion")
        servidor.cerrarSesion(token)
        motivoCierre = motivo
        token = ""
        _usuario.value = null
        clientes = listOf()
        recordados.clear()
        _pedidos.value = listOf()
    }

    // devuelve el usuario y el correo oculto al que se "mando" el codigo
    suspend fun solicitarRecuperacion(usuarioOCorreo: String): Pair<String, String> {
        if (usuarioOCorreo.isBlank()) throw DatoInvalidoException("Escribe tu usuario o correo")
        val enviado = servidor.solicitarCodigo(usuarioOCorreo)
        avisar(Aviso(TipoAviso.CUENTA, "Codigo de recuperacion", "Tu codigo es ${enviado.codigo}, vence en 5 minutos"))
        registrar(TipoActividad.SESION, "Se pidio recuperar la clave de '${enviado.usuario}'")
        return enviado.usuario to ocultarCorreo(enviado.correo)
    }

    suspend fun restablecerClave(usuario: String, codigo: String, nueva: String, confirmacion: String) {
        if (codigo.trim().length != 6) throw DatoInvalidoException("El codigo tiene 6 numeros")
        errorClave(nueva)?.let { throw DatoInvalidoException(it) }
        if (nueva != confirmacion) throw DatoInvalidoException("Las claves no coinciden")
        servidor.restablecerClave(usuario, codigo, nueva)
        registrar(TipoActividad.SESION, "Se cambio la clave de '$usuario'")
    }

    suspend fun cargarClientes() {
        clientes = servidor.traerClientes(token)
    }

    suspend fun cargarPedidos() {
        _pedidos.value = servidor.traerPedidos(token)
    }

    fun validarCliente(nombre: String, correo: String, telefono: String, direccion: String, preferencias: String, id: Int = 0): Cliente {
        val error = errorNombre(nombre) ?: errorCorreo(correo) ?: errorTelefono(telefono) ?: errorDireccion(direccion)
        if (error != null) throw DatoInvalidoException(error)
        val telefonoListo = formatearTelefono(telefono)!!

        val cliente = Cliente(nombre.trim(), correo.trim().lowercase(), telefonoListo, direccion.trim(), preferencias.trim(), id)
        if (clientes.any { it.mismoCorreo(cliente) && it.id != id }) throw DatoInvalidoException("Ya hay un cliente con ese correo")
        return cliente
    }

    fun validarPedido(
        cliente: Cliente,
        productos: List<Producto>,
        direccion: String,
        tamano: Tamano = Tamano.MEDIANA,
        entrega: PreferenciaEntrega = PreferenciaEntrega.LO_ANTES_POSIBLE,
        notas: String = "",
        fecha: LocalDate = LocalDate.now(),
    ): Pedido {
        errorDireccion(direccion)?.let { throw DatoInvalidoException(it) }
        if (productos.isEmpty()) throw DatoInvalidoException("El pedido no tiene productos")
        if (productos.none { it.categoria == Categoria.PIZZA }) throw DatoInvalidoException("El pedido tiene que llevar al menos una pizza")
        for ((producto, cantidad) in productos.groupingBy { it }.eachCount()) {
            if (!cantidadValida(cantidad)) throw DatoInvalidoException("Demasiadas ${producto.nombre}")
        }
        if (notas.length > 120) throw DatoInvalidoException("Las notas pueden tener hasta 120 caracteres")
        return Pedido(cliente, productos, direccion.trim(), fecha, tamano = tamano, entrega = entrega, notas = notas.trim())
    }

    suspend fun registrarCliente(cliente: Cliente) {
        val guardado = servidor.guardarCliente(token, cliente)
        clientes = clientes + guardado
        registrar(TipoActividad.CLIENTE, "Registro al cliente ${guardado.nombre}", clienteId = guardado.id)
    }

    suspend fun actualizarCliente(cliente: Cliente) {
        servidor.actualizarCliente(token, cliente)
        clientes = clientes.map { if (it.id == cliente.id) cliente else it }
        _pedidos.value = _pedidos.value.map { if (it.cliente.id == cliente.id) it.copy(cliente = cliente) else it }
        registrar(TipoActividad.CLIENTE, "Actualizo los datos de ${cliente.nombre}", clienteId = cliente.id)
    }

    suspend fun eliminarCliente(id: Int) {
        val cliente = clientes.find { it.id == id } ?: throw DatoInvalidoException("El cliente ya no existe")
        servidor.eliminarCliente(token, id)
        clientes = clientes.filter { it.id != id }
        registrar(TipoActividad.CLIENTE, "Elimino al cliente ${cliente.nombre}", clienteId = id)
    }

    suspend fun agregarPedido(pedido: Pedido) {
        val guardado = servidor.guardarPedido(token, pedido)
        _pedidos.value = _pedidos.value + guardado
        registrar(
            TipoActividad.PEDIDO,
            "Nuevo pedido #${guardado.id} de ${guardado.cliente.nombre}: ${guardado.pizzas} pizzas ${guardado.tamano.texto.lowercase()}, total ${pesos(guardado.total)}",
            guardado.id,
            guardado.cliente.id
        )
    }

    // solo se cambian los datos, el estado y el numero quedan igual
    suspend fun modificarPedido(id: Int, cambios: Pedido) {
        val pedido = pedido(id) ?: throw DatoInvalidoException("El pedido #$id ya no existe")
        if (pedido.estado != EstadoPedido.PREPARANDO) throw DatoInvalidoException("Solo se pueden modificar pedidos en preparacion")
        val actualizado = pedido.copy(
            cliente = cambios.cliente,
            productos = cambios.productos,
            direccion = cambios.direccion,
            tamano = cambios.tamano,
            entrega = cambios.entrega,
            notas = cambios.notas
        )
        servidor.actualizarPedido(token, actualizado)
        reemplazar(actualizado)
        registrar(TipoActividad.PEDIDO, "Modifico el pedido #$id, nuevo total ${pesos(actualizado.total)}", id, actualizado.cliente.id)
    }

    suspend fun eliminarPedido(id: Int) {
        val pedido = pedido(id) ?: throw DatoInvalidoException("El pedido #$id ya no existe")
        if (pedido.estado == EstadoPedido.EN_CAMINO) throw DatoInvalidoException("El pedido #$id va en camino, no se puede eliminar")
        servidor.eliminarPedido(token, id)
        _pedidos.value = _pedidos.value.filter { it.id != id }
        registrar(TipoActividad.PEDIDO, "Elimino el pedido #$id de ${pedido.cliente.nombre}", id, pedido.cliente.id)
    }

    private fun reemplazar(pedido: Pedido) {
        _pedidos.value = _pedidos.value.map { if (it.id == pedido.id) pedido else it }
    }

    // al despachar, si nadie lo eligio, se le da al repartidor que tenga menos pedidos en camino
    suspend fun cambiarEstado(id: Int, estado: EstadoPedido): Pedido? {
        val pedido = pedido(id) ?: return null
        val permitido = when (pedido.estado) {
            EstadoPedido.PREPARANDO -> estado == EstadoPedido.EN_CAMINO || estado == EstadoPedido.CANCELADO
            EstadoPedido.EN_CAMINO -> estado == EstadoPedido.ENTREGADO
            else -> false
        }
        if (!permitido) throw DatoInvalidoException("El pedido #$id esta ${pedido.estado.texto.lowercase()}, no puede pasar a ${estado.texto.lowercase()}")

        var actualizado = pedido.copy(estado = estado)
        if (estado == EstadoPedido.EN_CAMINO) {
            val enCamino = _pedidos.value.filter { it.estado == EstadoPedido.EN_CAMINO }
            val repartidor = pedido.repartidor ?: servidor.repartidores.minBy { r -> enCamino.count { it.repartidor == r.nombre } }.nombre
            actualizado = actualizado.copy(repartidor = repartidor, llegaA = System.currentTimeMillis() + TIEMPO_ENTREGA)
        }
        servidor.actualizarPedido(token, actualizado)
        reemplazar(actualizado)
        registrar(TipoActividad.ESTADO, "Pedido #$id: ${pedido.estado.texto} -> ${estado.texto}", id, pedido.cliente.id)
        avisarEstado(actualizado)
        if (estado == EstadoPedido.ENTREGADO) revisarPromoFidelidad(actualizado.cliente)
        return actualizado
    }

    private fun avisarEstado(pedido: Pedido) {
        val texto = when (pedido.estado) {
            EstadoPedido.EN_CAMINO -> "${pedido.repartidor} lleva tu pedido a ${pedido.direccion}, llega cerca de las ${hora(pedido.llegaA)}"
            EstadoPedido.ENTREGADO -> "${pedido.cliente.nombre} recibio su pedido. Total ${pesos(pedido.total)}"
            EstadoPedido.CANCELADO -> "El pedido de ${pedido.cliente.nombre} fue cancelado"
            EstadoPedido.PREPARANDO -> return
        }
        avisar(Aviso(TipoAviso.ESTADO, "Pedido #${pedido.id} ${pedido.estado.texto.lowercase()}", texto, pedido.id, pedido.cliente.id, pedido.estado))
    }

    // el repartidor confirma la entrega aunque en la app este otro usuario o nadie
    fun confirmarEntrega(id: Int): Pedido? {
        val entregado = servidor.confirmarEntrega(id) ?: return null
        if (pedido(id) != null) reemplazar(entregado)
        registrar(TipoActividad.ESTADO, "Pedido #$id: En camino -> Entregado", id, entregado.cliente.id, entregado.repartidor)
        avisarEstado(entregado)
        revisarPromoFidelidad(entregado.cliente)
        return entregado
    }

    // cada 3 pedidos entregados el cliente recibe una promocion
    private fun revisarPromoFidelidad(cliente: Cliente) {
        val entregados = servidor.pedidosGuardados().count { it.cliente.id == cliente.id && it.estado == EstadoPedido.ENTREGADO }
        if (entregados > 0 && entregados % PEDIDOS_PARA_PROMO == 0) {
            avisar(
                Aviso(
                    TipoAviso.PROMOCION,
                    "Promocion para ${cliente.nombre}",
                    "Ya llevas $entregados pedidos, el proximo tiene 15% de descuento",
                    clienteId = cliente.id
                )
            )
        }
    }

    suspend fun asignarRepartidor(id: Int, repartidor: String) {
        val pedido = pedido(id) ?: throw DatoInvalidoException("El pedido #$id ya no existe")
        if (!pedido.enCurso) throw DatoInvalidoException("El pedido #$id ya esta ${pedido.estado.texto.lowercase()}")
        if (servidor.repartidores.none { it.nombre == repartidor }) throw DatoInvalidoException("Ese repartidor no existe")
        val actualizado = pedido.copy(repartidor = repartidor)
        servidor.actualizarPedido(token, actualizado)
        reemplazar(actualizado)
        registrar(TipoActividad.REPARTO, "Pedido #$id asignado a $repartidor", id, pedido.cliente.id)
    }

    // lo llama el servicio cuando al repartidor le queda poco
    fun avisarProximo(id: Int) {
        val pedido = servidor.pedidosGuardados().find { it.id == id } ?: return
        if (pedido.estado != EstadoPedido.EN_CAMINO) return
        avisar(
            Aviso(
                TipoAviso.PROXIMO,
                "Tu pedido #$id esta por llegar",
                "${pedido.repartidor} esta a menos de 2 minutos de ${pedido.direccion}",
                id,
                pedido.cliente.id
            )
        )
    }

    // recordatorio para el personal de los pedidos que llevan mucho en preparacion (una vez por pedido)
    fun revisarPendientes(ahora: Long = System.currentTimeMillis()): List<Pedido> {
        if (!esPersonal()) return emptyList()
        val atrasados = _pedidos.value.filter {
            it.estado == EstadoPedido.PREPARANDO && ahora - it.creadoEn > LIMITE_PREPARACION && it.id !in recordados
        }
        for (pedido in atrasados) {
            recordados.add(pedido.id)
            val minutos = (ahora - pedido.creadoEn) / 60_000
            avisar(
                Aviso(
                    TipoAviso.RECORDATORIO,
                    "Pedido #${pedido.id} sin despachar",
                    "Lleva ${if (minutos < 1) "mas de 1" else minutos} min en preparacion, asignale un repartidor",
                    pedido.id
                )
            )
        }
        return atrasados
    }

    fun agregarNota(texto: String, pedidoId: Int?) {
        if (texto.isBlank()) throw DatoInvalidoException("La nota esta vacia")
        if (texto.length > 200) throw DatoInvalidoException("La nota puede tener hasta 200 caracteres")
        if (pedidoId != null && pedido(pedidoId) == null) throw DatoInvalidoException("El pedido #$pedidoId no existe")
        registrar(TipoActividad.NOTA, texto.trim(), pedidoId, pedidoId?.let { pedido(it)?.cliente?.id })
    }

    fun editarNota(id: Int, texto: String) {
        val nota = _actividades.value.find { it.id == id } ?: throw DatoInvalidoException("La nota ya no existe")
        if (nota.tipo != TipoActividad.NOTA) throw DatoInvalidoException("Solo se pueden editar las notas")
        if (texto.isBlank()) throw DatoInvalidoException("La nota esta vacia")
        _actividades.value = _actividades.value.map { if (it.id == id) it.copy(descripcion = texto.trim() + " (editada)") else it }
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

fun hora(milis: Long?): String {
    if (milis == null) return "-"
    val hora = LocalTime.ofInstant(Instant.ofEpochMilli(milis), ZoneId.systemDefault())
    return hora.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
}

