// stock de ingredientes, el Map es clave = ingrediente y valor = cantidad
class Inventario(
    stockInicial: Map<String, Int>,
) {
    private val stock = stockInicial.toMutableMap()

    fun cantidad(ingrediente: String): Int = stock[ingrediente] ?: 0

    fun ingredientes(): Set<String> = stock.keys

    // suma lo que piden todas las pizzas, ej: 2 pepperoni + 1 napolitana usan 6 de queso
    fun necesarios(productos: List<Producto>): Map<String, Int> {
        val total = mutableMapOf<String, Int>()
        for (producto in productos) {
            for ((ingrediente, porPizza) in producto.ingredientes) {
                total[ingrediente] = (total[ingrediente] ?: 0) + porPizza
            }
        }
        return total
    }

    // lo que falta de cada ingrediente (si esta vacio alcanza)
    fun faltantes(productos: List<Producto>): Map<String, Int> =
        necesarios(productos)
            .mapValues { (ingrediente, necesita) -> necesita - cantidad(ingrediente) }
            .filterValues { it > 0 }

    // paso 1: con when reviso si se puede aceptar el pedido
    fun hayStockPara(productos: List<Producto>): Boolean {
        val faltan = faltantes(productos)
        when {
            faltan.isEmpty() -> {
                println("Hay ingredientes suficientes para el pedido.")
                return true
            }
            faltan.size == 1 -> println("Falta 1 ingrediente:")
            else -> println("Faltan ${faltan.size} ingredientes:")
        }
        faltan.forEach { (ingrediente, cuanto) ->
            println("  - $ingrediente: faltan $cuanto (hay ${cantidad(ingrediente)})")
            println("    Para reponer: ${pasosReabastecer(ingrediente)}")
        }
        return false
    }

    // que hacer segun lo que falte, a cada uno se le pide a alguien distinto
    private fun pasosReabastecer(ingrediente: String): String =
        when (ingrediente) {
            "masa" -> "preparar masa nueva en la cocina (necesita 1 hora de levado)"
            "salsa" -> "cocinar salsa con tomates de la bodega"
            "queso", "pepperoni" -> "llamar al proveedor de lacteos y cecinas, llega al otro dia"
            "tomate", "pimenton", "champinones", "aceitunas" -> "comprar en la feria o al proveedor de verduras"
            else -> "avisar al administrador para que lo pida"
        }

    // descuenta lo que usa el pedido, solo si alcanza
    fun reservar(productos: List<Producto>): Boolean {
        if (faltantes(productos).isNotEmpty()) return false
        necesarios(productos).forEach { (ingrediente, usa) -> stock[ingrediente] = cantidad(ingrediente) - usa }
        return true
    }

    // paso 2: le paso la receta (lista de ingredientes con su cantidad) y cuantas pizzas,
    // calcula cuanto se necesita para el lote y lo descuenta del inventario
    fun prepararLote(
        receta: Map<String, Int>,
        pizzas: Int,
    ): Map<String, Int> {
        if (pizzas <= 0) throw IllegalArgumentException("La cantidad de pizzas del lote tiene que ser mayor a 0")
        val lote = receta.mapValues { (_, porPizza) -> porPizza * pizzas }
        val noAlcanza = lote.filter { (ingrediente, usa) -> usa > cantidad(ingrediente) }
        if (noAlcanza.isNotEmpty()) {
            throw IllegalStateException("No alcanza para el lote: ${noAlcanza.keys.joinToString(", ")}")
        }
        lote.forEach { (ingrediente, usa) -> stock[ingrediente] = cantidad(ingrediente) - usa }
        return lote
    }

    // paso 4: no se puede cargar una cantidad negativa
    fun agregar(
        ingrediente: String,
        cantidadNueva: Int,
    ) {
        if (cantidadNueva < 0) throw IllegalArgumentException("No se puede agregar una cantidad negativa ($cantidadNueva)")
        stock[ingrediente] = cantidad(ingrediente) + cantidadNueva
    }

    fun mostrar() {
        stock.forEach { (ingrediente, cantidad) -> println("  %-12s %3d".format(ingrediente, cantidad)) }
    }
}
