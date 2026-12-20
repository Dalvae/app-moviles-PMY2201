package com.example.pizzeria.datos

import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.SesionExpiradaException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PizzeriaTest {

    private val menu = Menu()

    private fun pizzeriaCon(usuario: String = "admin", clave: String = "pizza123"): Pizzeria = runBlocking {
        val pizzeria = Pizzeria(ServidorPizzeria(conDemora = false))
        pizzeria.iniciarSesion(usuario, clave)
        pizzeria.cargarClientes()
        pizzeria.cargarPedidos()
        pizzeria
    }

    @Test
    fun ingresaConClaveCorrecta() {
        val pizzeria = pizzeriaCon()
        assertTrue(pizzeria.haySesion())
        assertEquals(Rol.ADMIN, pizzeria.usuario?.rol)
        assertEquals(4, pizzeria.pedidos().size)
    }

    @Test
    fun claveMalaAvisaCuantosIntentosQuedanYDespuesBloquea() = runBlocking<Unit> {
        val servidor = ServidorPizzeria(conDemora = false)
        val e1 = assertThrows(DatoInvalidoException::class.java) { runBlocking { servidor.iniciarSesion("admin", "mala", 0) } }
        assertEquals("Usuario o clave incorrectos, te quedan 2 intentos", e1.message)
        assertThrows(DatoInvalidoException::class.java) { runBlocking { servidor.iniciarSesion("admin", "mala", 0) } }
        val e3 = assertThrows(DatoInvalidoException::class.java) { runBlocking { servidor.iniciarSesion("admin", "mala", 0) } }
        assertTrue(e3.message!!.startsWith("Cuenta bloqueada"))
        // bloqueada aunque ahora ponga la clave buena
        assertThrows(DatoInvalidoException::class.java) { runBlocking { servidor.iniciarSesion("admin", "pizza123", 1_000) } }
        // pasado el bloqueo entra
        assertEquals("admin", servidor.iniciarSesion("admin", "pizza123", 31_000).usuario.nombre)
    }

    @Test
    fun elIngresoFallidoQuedaEnElRegistro() {
        val pizzeria = Pizzeria(ServidorPizzeria(conDemora = false))
        assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.iniciarSesion("admin", "nop") } }
        assertEquals(TipoActividad.SESION, pizzeria.actividades().last().tipo)
        assertTrue(pizzeria.actividades().last().descripcion.contains("fallido"))
    }

    @Test
    fun elClienteSoloVeSusPedidosYNoPuedeCrear() {
        val pizzeria = pizzeriaCon("vale", "vale123")
        assertFalse(pizzeria.esPersonal())
        assertEquals(2, pizzeria.pedidos().size)
        assertTrue(pizzeria.pedidos().all { it.cliente.nombre == "Valentina Rojas" })
        val pedido = pizzeria.validarPedido(pizzeria.clientes().first(), listOf(menu.pepperoni), "Los Leones 1240")
        val e = assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.agregarPedido(pedido) } }
        assertEquals("Tu usuario no tiene permiso para esto", e.message)
    }

    @Test
    fun recuperarClaveConCodigo() = runBlocking<Unit> {
        val servidor = ServidorPizzeria(conDemora = false)
        val enviado = servidor.solicitarCodigo("vale.rojas@gmail.com", 0)
        assertEquals("vale", enviado.usuario)
        assertThrows(DatoInvalidoException::class.java) { runBlocking { servidor.restablecerClave("vale", "000000", "nueva123", 0) } }
        servidor.restablecerClave("vale", enviado.codigo, "nueva123", 1_000)
        assertThrows(DatoInvalidoException::class.java) { runBlocking { servidor.iniciarSesion("vale", "vale123") } }
        assertEquals(Rol.CLIENTE, servidor.iniciarSesion("vale", "nueva123").usuario.rol)
    }

    @Test
    fun elCodigoVence() = runBlocking<Unit> {
        val servidor = ServidorPizzeria(conDemora = false)
        val enviado = servidor.solicitarCodigo("admin", 0)
        val e = assertThrows(DatoInvalidoException::class.java) {
            runBlocking { servidor.restablecerClave("admin", enviado.codigo, "nueva123", ServidorPizzeria.VIGENCIA_CODIGO + 1) }
        }
        assertEquals("El codigo vencio, pide uno nuevo", e.message)
    }

    @Test
    fun claveNuevaTieneQueSerSegura() {
        val pizzeria = Pizzeria(ServidorPizzeria(conDemora = false))
        val corta = assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.restablecerClave("admin", "123456", "abc", "abc") } }
        assertTrue(corta.message!!.contains("6 caracteres"))
        val distinta = assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.restablecerClave("admin", "123456", "pizza999", "pizza998") } }
        assertEquals("Las claves no coinciden", distinta.message)
        assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.solicitarRecuperacion("nadie") } }
    }

    @Test
    fun validaClientes() {
        val pizzeria = pizzeriaCon()
        assertEquals("Falta el nombre", runCatching { pizzeria.validarCliente("", "a@b.cl", "912345678", "Calle 123", "") }.exceptionOrNull()?.message)
        assertEquals("Ya hay un cliente con ese correo", runCatching { pizzeria.validarCliente("Otra", "vale.rojas@gmail.com", "912345678", "Calle 123", "") }.exceptionOrNull()?.message)
        // al editar a la misma persona no reclama por su propio correo
        assertEquals("Vale R", pizzeria.validarCliente("Vale R", "vale.rojas@gmail.com", "912345678", "Calle 123", "", id = 1).nombre)
    }

    @Test
    fun crudDeClientes() = runBlocking<Unit> {
        val pizzeria = pizzeriaCon()
        pizzeria.registrarCliente(pizzeria.validarCliente("Ana Diaz", "ana@gmail.com", "987654321", "Irarrazaval 2000, Nunoa", "Bebida light"))
        val ana = pizzeria.clientes().last()
        assertEquals(4, ana.id)

        pizzeria.actualizarCliente(ana.copy(telefono = "+56 (9) 1111-2222"))
        assertEquals("+56 (9) 1111-2222", pizzeria.clientes().last().telefono)

        pizzeria.eliminarCliente(ana.id)
        assertEquals(3, pizzeria.clientes().size)
        assertEquals(3, pizzeria.actividades().count { it.tipo == TipoActividad.CLIENTE })
    }

    @Test
    fun noSeEliminaUnClienteConPedidosEnCurso() {
        val pizzeria = pizzeriaCon()
        val e = assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.eliminarCliente(2) } }
        assertEquals("El cliente tiene pedidos en curso, no se puede eliminar", e.message)
    }

    @Test
    fun elTamanoCambiaElPrecio() {
        val vale = pizzeriaCon().clientes().first()
        val mediana = Pedido(vale, listOf(menu.cuatroQuesos, menu.bebida), "Calle 123")
        val familiar = mediana.copy(tamano = Tamano.FAMILIAR)
        assertEquals(9990 + 2490, mediana.subtotal)
        assertEquals(mediana.subtotal + 3500, familiar.subtotal)
        assertEquals(listOf("Mozzarella", "Parmesano", "Gouda", "Azul"), mediana.ingredientes())
    }

    @Test
    fun pedidoSinPizzaNoSirve() {
        val pizzeria = pizzeriaCon()
        val e = assertThrows(DatoInvalidoException::class.java) {
            pizzeria.validarPedido(pizzeria.clientes().first(), listOf(menu.bebida), "Los Leones 1240")
        }
        assertEquals("El pedido tiene que llevar al menos una pizza", e.message)
    }

    @Test
    fun crearModificarYEliminarPedido() = runBlocking<Unit> {
        val pizzeria = pizzeriaCon()
        val vale = pizzeria.clientes().first()
        pizzeria.agregarPedido(pizzeria.validarPedido(vale, listOf(menu.pepperoni), "Los Leones 1240", Tamano.PERSONAL, PreferenciaEntrega.LLAMAR, "Tocar timbre"))
        val nuevo = pizzeria.pedidos().last()
        assertEquals(5, nuevo.id)
        assertEquals("Tocar timbre", nuevo.notas)

        pizzeria.modificarPedido(5, nuevo.copy(tamano = Tamano.FAMILIAR, productos = listOf(menu.pepperoni, menu.napolitana)))
        assertEquals(Tamano.FAMILIAR, pizzeria.pedido(5)?.tamano)
        assertEquals(EstadoPedido.PREPARANDO, pizzeria.pedido(5)?.estado)

        pizzeria.eliminarPedido(5)
        assertEquals(null, pizzeria.pedido(5))
        assertEquals(3, filtrarActividades(pizzeria.actividades(), "", TipoActividad.PEDIDO, 5).size)
    }

    @Test
    fun despacharAsignaRepartidorYNoSeDejaEliminar() = runBlocking<Unit> {
        val pizzeria = pizzeriaCon()
        val enCamino = pizzeria.cambiarEstado(3, EstadoPedido.EN_CAMINO)!!
        assertNotNull(enCamino.repartidor)
        assertNotNull(enCamino.llegaA)
        val e = assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.eliminarPedido(3) } }
        assertEquals("El pedido #3 va en camino, no se puede eliminar", e.message)
        assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.modificarPedido(3, enCamino) } }

        pizzeria.cambiarEstado(3, EstadoPedido.ENTREGADO)
        assertEquals(EstadoPedido.ENTREGADO, pizzeria.pedido(3)?.estado)
    }

    @Test
    fun noSePuedeSaltarEstados() {
        val pizzeria = pizzeriaCon()
        val e = assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.cambiarEstado(1, EstadoPedido.EN_CAMINO) } }
        assertEquals("El pedido #1 esta entregado, no puede pasar a en camino", e.message)
    }

    @Test
    fun asignarRepartidorAMano() = runBlocking<Unit> {
        val pizzeria = pizzeriaCon()
        pizzeria.asignarRepartidor(4, "Ignacio Pino")
        assertEquals("Ignacio Pino", pizzeria.cambiarEstado(4, EstadoPedido.EN_CAMINO)?.repartidor)
        assertThrows(DatoInvalidoException::class.java) { runBlocking { pizzeria.asignarRepartidor(4, "Nadie") } }
    }

    @Test
    fun recordatorioUnaSolaVezPorPedido() {
        val pizzeria = pizzeriaCon()
        val ahora = System.currentTimeMillis()
        assertEquals(0, pizzeria.revisarPendientes(ahora).size)
        assertEquals(listOf(3, 4), pizzeria.revisarPendientes(ahora + LIMITE_PREPARACION + 1_000).map { it.id })
        assertEquals(0, pizzeria.revisarPendientes(ahora + LIMITE_PREPARACION + 20_000).size)
    }

    @Test
    fun alTercerPedidoEntregadoLlegaPromocion() = runBlocking<Unit> {
        val pizzeria = pizzeriaCon()
        val vale = pizzeria.clientes().first()
        pizzeria.agregarPedido(pizzeria.validarPedido(vale, listOf(menu.pepperoni), vale.direccion))
        pizzeria.cambiarEstado(5, EstadoPedido.EN_CAMINO)
        pizzeria.avisarProximo(5)
        pizzeria.cambiarEstado(5, EstadoPedido.ENTREGADO)
        val avisos = pizzeria.actividades().filter { it.tipo == TipoActividad.AVISO }.map { it.descripcion }
        assertTrue(avisos.any { it.startsWith("Tu pedido #5 esta por llegar") })
        assertTrue(avisos.any { it.startsWith("Promocion para Valentina") })
    }

    @Test
    fun elRepartidorEntregaAunqueEsteConectadoElCliente() = runBlocking<Unit> {
        val servidor = ServidorPizzeria(conDemora = false)
        val pizzeria = Pizzeria(servidor)
        pizzeria.iniciarSesion("admin", "pizza123")
        pizzeria.cargarPedidos()
        pizzeria.cambiarEstado(3, EstadoPedido.EN_CAMINO)
        pizzeria.cerrarSesion()
        pizzeria.iniciarSesion("benja", "benja123")
        pizzeria.cargarPedidos()
        assertEquals(EstadoPedido.ENTREGADO, pizzeria.confirmarEntrega(3)?.estado)
        assertEquals(EstadoPedido.ENTREGADO, pizzeria.pedido(3)?.estado)
        assertEquals("Matias Gonzalez", pizzeria.actividades().last { it.tipo == TipoActividad.ESTADO }.usuario)
        // la segunda vez ya no hace nada
        assertEquals(null, pizzeria.confirmarEntrega(3))
    }

    @Test
    fun notasDelRegistro() {
        val pizzeria = pizzeriaCon()
        pizzeria.agregarNota("El cliente pide sin cebolla", 3)
        val nota = pizzeria.actividades().last()
        pizzeria.editarNota(nota.id, "El cliente pide sin cebolla ni aceituna")
        assertEquals("El cliente pide sin cebolla ni aceituna (editada)", pizzeria.actividades().last().descripcion)
        assertThrows(DatoInvalidoException::class.java) { pizzeria.agregarNota(" ", null) }
        assertThrows(DatoInvalidoException::class.java) { pizzeria.agregarNota("hola", 99) }
        assertThrows(DatoInvalidoException::class.java) { pizzeria.editarNota(1, "no es nota") }
    }

    @Test
    fun alCerrarSesionElTokenDejaDeServir() {
        val pizzeria = pizzeriaCon()
        pizzeria.cerrarSesion()
        assertThrows(SesionExpiradaException::class.java) { runBlocking { pizzeria.cargarPedidos() } }
    }
}
