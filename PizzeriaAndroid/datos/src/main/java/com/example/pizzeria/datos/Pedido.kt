package com.example.pizzeria.datos

import java.time.LocalDate

const val PORCENTAJE_IVA = 19 // los precios del menu son netos, el iva va al final

val PROMO_DESDE: LocalDate = LocalDate.of(2026, 11, 1)
val PROMO_HASTA: LocalDate = LocalDate.of(2026, 11, 15)
const val DESCUENTO_PERIODO = 10

fun enPromocion(fecha: LocalDate): Boolean = fecha in PROMO_DESDE..PROMO_HASTA

enum class EstadoPedido(val texto: String) {
    PREPARANDO("En preparacion"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado"),
}

// el precio del menu es de la mediana, las otras suben o bajan por cada pizza
enum class Tamano(val texto: String, val ajuste: Int) {
    PERSONAL("Personal", -2000),
    MEDIANA("Mediana", 0),
    FAMILIAR("Familiar", 3500),
}

enum class PreferenciaEntrega(val texto: String) {
    LO_ANTES_POSIBLE("Lo antes posible"),
    LLAMAR("Llamar al llegar"),
    SIN_CONTACTO("Sin contacto, dejar en conserjeria"),
}

data class Pedido(
    val cliente: Cliente,
    val productos: List<Producto>, // una entrada por unidad, 2 pepperoni = 2 entradas
    val direccion: String,
    val fecha: LocalDate = LocalDate.now(),
    val id: Int = 0, // lo pone el servidor al guardar
    val estado: EstadoPedido = EstadoPedido.PREPARANDO,
    val repartidor: String? = null,
    val tamano: Tamano = Tamano.MEDIANA,
    val entrega: PreferenciaEntrega = PreferenciaEntrega.LO_ANTES_POSIBLE,
    val notas: String = "",
    val creadoEn: Long = System.currentTimeMillis(),
    val llegaA: Long? = null, // hora estimada de entrega cuando va en camino
) {
    val pizzas: Int get() = productos.count { it.categoria == Categoria.PIZZA }

    val subtotal: Int get() = productos.sumOf { it.precio } + pizzas * tamano.ajuste

    val descuentoProductos: Int get() = productos.sumOf { it.precio * it.descuento / 100 }

    val descuentoFecha: Int get() = if (enPromocion(fecha)) (subtotal - descuentoProductos) * DESCUENTO_PERIODO / 100 else 0

    val iva: Int get() = (subtotal - descuentoProductos - descuentoFecha) * PORCENTAJE_IVA / 100

    val total: Int get() = subtotal - descuentoProductos - descuentoFecha + iva

    val enCurso: Boolean get() = estado == EstadoPedido.PREPARANDO || estado == EstadoPedido.EN_CAMINO

    // junta las entradas repetidas para mostrar "2 x Pepperoni"
    fun cantidades(): Map<Producto, Int> = productos.groupingBy { it }.eachCount()

    fun ingredientes(): List<String> = productos.filterIsInstance<Pizza>().flatMap { it.ingredientes }.distinct()
}
