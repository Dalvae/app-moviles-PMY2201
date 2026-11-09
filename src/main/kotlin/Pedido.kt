import java.time.LocalDate

const val PORCENTAJE_IVA = 19 // los precios del menu son netos, el iva va al final

class Pedido(
    val cliente: Cliente,
    val productos: List<Producto>, // una entrada por unidad, 2 pepperoni = 2 entradas
    val fecha: LocalDate = LocalDate.now(),
    val pedidosUnidos: Int = 1, // 1 = pedido normal, 2 o mas = se armo con el operador +
) {
    val subtotal: Int get() = productos.sumOf { it.precio }

    val descuentoProductos: Int get() = productos.sumOf { it.precio * it.descuento / 100 }

    val descuentoFecha: Int get() = if (enPromocion(fecha)) (subtotal - descuentoProductos) * DESCUENTO_PERIODO / 100 else 0

    val iva: Int get() = (subtotal - descuentoProductos - descuentoFecha) * PORCENTAJE_IVA / 100

    val total: Int get() = subtotal - descuentoProductos - descuentoFecha + iva

    // junta las entradas repetidas para mostrar "2 x Pepperoni"
    fun cantidades(): Map<Producto, Int> = productos.groupingBy { it }.eachCount()

    fun promocionables(): List<Producto> = cantidades().keys.filter { it.enPromocion }

    val esCombinado: Boolean get() = pedidosUnidos > 1

    // se queda con la fecha mas antigua para no perder la promo
    operator fun plus(otro: Pedido): Pedido {
        return Pedido(cliente, productos + otro.productos, minOf(fecha, otro.fecha), pedidosUnidos + otro.pedidosUnidos)
    }

    // para poder hacer val (cliente, productos, total) = pedido
    operator fun component1() = cliente

    operator fun component2() = productos

    operator fun component3() = total

    fun resumen(titulo: String) {
        val combinado = if (esCombinado) " - combinado de $pedidosUnidos pedidos con +" else ""
        println("---- $titulo ($fecha)$combinado ----")
        println("Cliente: $cliente")
        for ((producto, cantidad) in cantidades()) {
            val marca = if (producto.enPromocion) "  <- promo ${producto.descuento}%" else ""
            println("  ${producto.nombre.padEnd(14)} ${pesos(producto.precio).padStart(8)} x $cantidad$marca")
        }
        fun linea(etiqueta: String, monto: Int, resta: Boolean = false) {
            val valor = (if (resta) "-" else "") + pesos(monto)
            println("  ${etiqueta.padEnd(17)} ${valor.padStart(9)}")
        }
        linea("Subtotal:", subtotal)
        if (descuentoProductos > 0) linea("Dcto productos:", descuentoProductos, resta = true)
        if (descuentoFecha > 0) linea("Dcto $DESCUENTO_PERIODO% fechas:", descuentoFecha, resta = true)
        linea("IVA $PORCENTAJE_IVA%:", iva)
        linea("TOTAL:", total)
    }
}
