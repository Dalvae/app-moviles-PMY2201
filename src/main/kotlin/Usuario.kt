// clase base, cliente y repartidor comparten nombre y contacto
open class Usuario(
    val nombre: String,
    val telefono: String,
    val correo: String,
) {
    // cada hijo la sobreescribe a su manera (polimorfismo)
    open fun describir(): String = "$nombre | $telefono | $correo"
}

class Cliente(
    nombre: String,
    telefono: String,
    correo: String,
    val direccion: String,
) : Usuario(nombre, telefono, correo) {
    override fun describir(): String = "Cliente: ${super.describir()} | $direccion"
}

class Repartidor(
    nombre: String,
    telefono: String,
    val distanciaKm: Double, // que tan lejos esta del local
    var disponible: Boolean = true,
) : Usuario(nombre, telefono, "$nombre@pizzeria.cl".lowercase()) {
    override fun describir(): String {
        val estado = if (disponible) "disponible" else "ocupado"
        return "Repartidor: $nombre a $distanciaKm km ($estado)"
    }

    // lo saca del local y lo deja ocupado hasta que vuelva
    fun tomarPedido(pedido: Pedido) {
        pedido.repartidor = this
        pedido.cambiarEstado(EstadoPedido.EN_CAMINO)
        disponible = false
    }

    fun entregarPedido(pedido: Pedido) {
        pedido.cambiarEstado(EstadoPedido.ENTREGADO)
        disponible = true
        println("  $nombre entrego el pedido ${pedido.id} a ${pedido.cliente.nombre}")
    }
}

// con find saco el primero disponible, como la lista va ordenada por distancia es el mas cercano
fun repartidorMasCercano(repartidores: List<Repartidor>): Repartidor? =
    repartidores.sortedBy { it.distanciaKm }.find { it.disponible }
