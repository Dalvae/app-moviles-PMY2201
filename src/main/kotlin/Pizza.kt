// cada pizza tiene su receta: que ingredientes usa y cuantas unidades por pizza
data class Pizza(
    val nombrePizza: String,
    val precioUnitario: Int,
    val receta: Map<String, Int>,
)

// el menu de la pizzeria, asi el usuario elige en vez de escribir el nombre
val menuPizzas =
    listOf(
        Pizza("Pepperoni", 8990, mapOf("masa" to 1, "salsa" to 1, "queso" to 2, "pepperoni" to 2)),
        Pizza("Cuatro Quesos", 9990, mapOf("masa" to 1, "salsa" to 1, "queso" to 4)),
        Pizza("Napolitana", 8490, mapOf("masa" to 1, "salsa" to 1, "queso" to 2, "tomate" to 2, "aceitunas" to 1)),
        Pizza("Vegetariana", 8790, mapOf("masa" to 1, "salsa" to 1, "queso" to 1, "tomate" to 1, "pimenton" to 2, "champinones" to 2)),
    )
