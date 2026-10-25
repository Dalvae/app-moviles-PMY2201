enum class EstadoPedido(
    val texto: String,
) {
    PREPARACION("Preparacion"),
    EN_CAMINO("En Camino"),
    ENTREGADO("Entregado"),
    RECHAZADO("Rechazado"),
}

const val MINIMO_DESCUENTO = 3 // mas de 3 pizzas tiene descuento
const val PORCENTAJE_DESCUENTO = 10

// una linea del carrito: que pizza y cuantas
data class ItemPedido(
    val pizza: Pizza,
    val cantidad: Int,
) {
    val subtotal: Int get() = pizza.precioUnitario * cantidad
}

class Pedido(
    val idPedido: Int,
    val cliente: Cliente,
    val items: List<ItemPedido>,
) {
    // estos dos son var porque cambian despues de crear el pedido
    var estadoPedido: EstadoPedido = EstadoPedido.PREPARACION
    var repartidor: Repartidor? = null

    // el descuento cuenta todas las pizzas del pedido, no solo las de un tipo
    val cantidadPizzas: Int get() = items.sumOf { it.cantidad }
    val subtotal: Int get() = items.sumOf { it.subtotal }

    // paso 3: descuento del 10% si son mas de 3 pizzas
    val tieneDescuento: Boolean get() = cantidadPizzas > MINIMO_DESCUENTO
    val descuento: Int get() = if (tieneDescuento) subtotal * PORCENTAJE_DESCUENTO / 100 else 0
    val totalPedido: Int get() = subtotal - descuento
}

// formato de pesos chilenos, ej: 8990 -> $8.990
fun pesos(monto: Int): String = "$" + "%,d".format(monto).replace(',', '.')
