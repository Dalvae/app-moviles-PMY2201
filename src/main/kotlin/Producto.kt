// semana 2: la pizza paso a ser Producto como pide el enunciado
// ingredientes = receta, cuanto usa de cada cosa por pizza
class Producto(
    val nombre: String,
    val precio: Int,
    val ingredientes: Map<String, Int>,
) {
    init {
        // si alguien carga un precio malo que reviente aca y no en el total
        require(precio > 0) { "El precio de $nombre no es valido: $precio" }
    }

    fun detallarProducto(): String {
        val lista = ingredientes.keys.joinToString(", ")
        return "$nombre - ${pesos(precio)} (lleva: $lista)"
    }
}

// el menu de la pizzeria, el usuario elige por numero
val menu =
    listOf(
        Producto("Pepperoni", 8990, mapOf("masa" to 1, "salsa" to 1, "queso" to 2, "pepperoni" to 2)),
        Producto("Cuatro Quesos", 9990, mapOf("masa" to 1, "salsa" to 1, "queso" to 4)),
        Producto("Napolitana", 8490, mapOf("masa" to 1, "salsa" to 1, "queso" to 2, "tomate" to 2, "aceitunas" to 1)),
        Producto("Vegetariana", 8790, mapOf("masa" to 1, "salsa" to 1, "queso" to 1, "tomate" to 1, "pimenton" to 2, "champinones" to 2)),
    )

// formato de pesos chilenos, ej: 8990 -> $8.990
fun pesos(monto: Int): String = "$" + "%,d".format(monto).replace(',', '.')
