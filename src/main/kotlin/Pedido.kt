enum class EstadoPedido(
    val texto: String,
) {
    EN_PREPARACION("En preparacion"),
    LISTO("Listo"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado"),
    RECHAZADO("Rechazado"),
}

const val MINIMO_DESCUENTO = 3 // mas de 3 pizzas tiene descuento
const val PORCENTAJE_DESCUENTO = 10
const val PORCENTAJE_IVA = 19 // los precios del menu son netos, el iva se suma al final

// lo que devuelve calcularTotal, asi no tengo que calcular todo de nuevo para el resumen
data class Totales(
    val subtotal: Int,
    val descuento: Int,
    val impuesto: Int,
    val total: Int,
)

// paso 2: total con descuento (si son mas de 3 pizzas) y despues el iva
fun calcularTotal(
    productos: List<Producto>,
    costoEnvio: Int = 0,
): Totales {
    val subtotal = productos.sumOf { it.precio }
    val descuento = if (productos.size > MINIMO_DESCUENTO) subtotal * PORCENTAJE_DESCUENTO / 100 else 0
    val impuesto = (subtotal - descuento) * PORCENTAJE_IVA / 100
    return Totales(subtotal, descuento, impuesto, subtotal - descuento + impuesto + costoEnvio)
}

class Pedido(
    val id: Int,
    val cliente: Cliente,
    val productos: List<Producto>,
    val notas: String? = null, // opcional, el cliente puede no escribir nada
    val costoEnvio: Int = 0,
    estadoInicial: EstadoPedido = EstadoPedido.EN_PREPARACION,
) {
    var estado: EstadoPedido = estadoInicial
        private set // despues de creado solo se cambia con cambiarEstado
    var repartidor: Repartidor? = null

    fun calcularTotal(): Totales = calcularTotal(productos, costoEnvio)

    fun cambiarEstado(nuevo: EstadoPedido) {
        println("  Pedido $id: ${estado.texto} -> ${nuevo.texto}")
        estado = nuevo
    }

    // la lista trae una entrada por pizza, aca las junto para mostrar "2 x Pepperoni"
    fun cantidades(): Map<Producto, Int> = productos.groupingBy { it }.eachCount()

    // listo o en camino ya salio de la cocina, eso cuento como completado
    fun estaCompletado(): Boolean =
        estado == EstadoPedido.LISTO || estado == EstadoPedido.EN_CAMINO || estado == EstadoPedido.ENTREGADO
}
