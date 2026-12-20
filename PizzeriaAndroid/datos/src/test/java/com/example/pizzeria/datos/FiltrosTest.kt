package com.example.pizzeria.datos

import org.junit.Assert.assertEquals
import org.junit.Test

class FiltrosTest {

    private val menu = Menu()
    private val ana = Cliente("Ana", "ana@gmail.com", "+56 (9) 1111-1111", id = 1)
    private val beto = Cliente("Beto", "beto@gmail.com", "+56 (9) 2222-2222", id = 2)
    private val pedidos = listOf(
        Pedido(ana, listOf(menu.pepperoni), "Los Leones 1240", id = 1, estado = EstadoPedido.ENTREGADO, repartidor = "Camila Herrera"),
        Pedido(beto, listOf(menu.cuatroQuesos, menu.cuatroQuesos), "Gran Avenida 5560", id = 2),
        Pedido(ana, listOf(menu.napolitana), "Los Leones 1240", id = 3, estado = EstadoPedido.EN_CAMINO, repartidor = "Matias Gonzalez"),
    )

    @Test
    fun filtraPorEstadoYTexto() {
        assertEquals(listOf(3), filtrarPedidos(pedidos, "", EstadoPedido.EN_CAMINO, OrdenPedidos.RECIENTES).map { it.id })
        assertEquals(listOf(3, 1), filtrarPedidos(pedidos, "ana", null, OrdenPedidos.RECIENTES).map { it.id })
        assertEquals(listOf(2), filtrarPedidos(pedidos, "#2", null, OrdenPedidos.RECIENTES).map { it.id })
        assertEquals(listOf(1), filtrarPedidos(pedidos, "camila", null, OrdenPedidos.RECIENTES).map { it.id })
    }

    @Test
    fun ordena() {
        assertEquals(listOf(1, 2, 3), filtrarPedidos(pedidos, "", null, OrdenPedidos.ANTIGUOS).map { it.id })
        assertEquals(2, filtrarPedidos(pedidos, "", null, OrdenPedidos.TOTAL).first().id)
        assertEquals("Ana", filtrarPedidos(pedidos, "", null, OrdenPedidos.CLIENTE).first().cliente.nombre)
    }

    @Test
    fun cuentaPorEstado() {
        val conteo = contarPorEstado(pedidos)
        assertEquals(1, conteo[EstadoPedido.PREPARANDO])
        assertEquals(null, conteo[EstadoPedido.CANCELADO])
    }

    @Test
    fun clientesPorPedidos() {
        assertEquals(listOf("Ana", "Beto"), filtrarClientes(listOf(beto, ana), pedidos, "", OrdenClientes.PEDIDOS).map { it.nombre })
        assertEquals(listOf("Beto"), filtrarClientes(listOf(beto, ana), pedidos, "2222", OrdenClientes.NOMBRE).map { it.nombre })
        assertEquals(listOf("Beto", "Ana"), filtrarClientes(listOf(ana, beto), pedidos, "", OrdenClientes.RECIENTES).map { it.nombre })
    }

    @Test
    fun actividadesLoMasNuevoPrimero() {
        val registro = listOf(
            Actividad(1, TipoActividad.SESION, "Ingreso", "admin"),
            Actividad(2, TipoActividad.PEDIDO, "Nuevo pedido #3", "admin", pedidoId = 3),
            Actividad(3, TipoActividad.ESTADO, "Pedido #3 en camino", "admin", pedidoId = 3),
        )
        assertEquals(listOf(3, 2), filtrarActividades(registro, "", null, 3).map { it.id })
        assertEquals(listOf(2), filtrarActividades(registro, "nuevo", null).map { it.id })
        assertEquals(listOf(1), filtrarActividades(registro, "", TipoActividad.SESION).map { it.id })
    }
}
