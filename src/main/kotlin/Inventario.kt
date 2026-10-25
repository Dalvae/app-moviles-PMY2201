// stock de ingredientes de la pizzeria
class Inventario(
    stockInicial: Map<String, Int>,
) {
    // es val porque siempre es el mismo mapa, lo que cambia son las cantidades adentro (por eso mutable)
    private val stock = stockInicial.toMutableMap()

    // cuantas unidades hay de un ingrediente
    fun ingredientesDisponibles(ingrediente: String): Int = stock[ingrediente] ?: 0

    // suma los ingredientes de todas las pizzas del pedido, ej: 2 pepperoni + 1 napolitana usan 6 de queso
    fun necesarios(items: List<ItemPedido>): Map<String, Int> {
        val total = mutableMapOf<String, Int>()
        for (item in items) {
            for ((ingrediente, porPizza) in item.pizza.receta) {
                total[ingrediente] = (total[ingrediente] ?: 0) + porPizza * item.cantidad
            }
        }
        return total
    }

    // devuelve los ingredientes que faltan para el pedido (vacio = alcanza)
    fun faltantes(items: List<ItemPedido>): Map<String, Int> =
        necesarios(items)
            .mapValues { (ingrediente, cantidad) -> cantidad - ingredientesDisponibles(ingrediente) }
            .filterValues { it > 0 }

    // paso 4: si falta algo no se toca el stock, si alcanza se descuenta lo que usa el pedido
    fun reservar(items: List<ItemPedido>): Boolean {
        if (faltantes(items).isNotEmpty()) return false
        necesarios(items).forEach { (ingrediente, cantidad) -> stock[ingrediente] = ingredientesDisponibles(ingrediente) - cantidad }
        return true
    }

    fun mostrar() {
        stock.forEach { (ingrediente, cantidad) -> println("  %-12s %3d".format(ingrediente, cantidad)) }
    }
}
