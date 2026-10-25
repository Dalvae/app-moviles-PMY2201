data class Repartidor(
    val nombre: String,
    val disponible: Boolean = true,
    var pedidosAsignados: Int = 0, // var porque sube cada vez que se le asigna un pedido
)

class Reparto(
    private val repartidores: List<Repartidor>,
) {
    // le paso el pedido al repartidor disponible con menos pedidos, si no hay ninguno devuelve null
    fun asignar(): Repartidor? {
        val elegido = repartidores.filter { it.disponible }.minByOrNull { it.pedidosAsignados }
        if (elegido != null) elegido.pedidosAsignados++
        return elegido
    }

    fun mostrar() {
        repartidores.forEach {
            val estado = if (it.disponible) "disponible" else "no disponible"
            println("  ${it.nombre} ($estado, ${it.pedidosAsignados} pedidos)")
        }
    }
}
