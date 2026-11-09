class Inventario(
    stockInicial: Map<String, Int>,
) {
    private val stock = stockInicial.toMutableMap()

    fun cantidad(ingrediente: String): Int = stock[ingrediente] ?: 0

    private fun necesarios(productos: List<Producto>): Map<String, Int> {
        val total = mutableMapOf<String, Int>()
        for (producto in productos) {
            for ((item, porUnidad) in producto.consumo) {
                total[item] = (total[item] ?: 0) + porUnidad
            }
        }
        return total
    }

    fun faltantes(productos: List<Producto>): Map<String, Int> =
        necesarios(productos)
            .mapValues { (ingrediente, necesita) -> necesita - cantidad(ingrediente) }
            .filterValues { it > 0 }

    // descuenta del stock, si no alcanza no toca nada y devuelve false
    fun reservar(productos: List<Producto>): Boolean {
        val faltan = faltantes(productos)
        if (faltan.isNotEmpty()) {
            println("  No alcanza el stock: " + faltan.entries.joinToString(", ") { "faltan ${it.value} de ${it.key}" })
            return false
        }
        necesarios(productos).forEach { (ingrediente, usa) -> stock[ingrediente] = cantidad(ingrediente) - usa }
        return true
    }

    fun mostrar() {
        stock.forEach { (ingrediente, cantidad) -> println("  %-12s %3d".format(ingrediente, cantidad)) }
    }
}
