package com.example.pizzeria.datos

enum class OrdenPedidos(val texto: String) {
    RECIENTES("Mas recientes"),
    ANTIGUOS("Mas antiguos"),
    TOTAL("Mayor total"),
    CLIENTE("Cliente A-Z"),
}

enum class OrdenClientes(val texto: String) {
    NOMBRE("Nombre A-Z"),
    RECIENTES("Mas recientes"),
    PEDIDOS("Mas pedidos"),
}

// busca por numero, cliente, direccion o repartidor
fun filtrarPedidos(pedidos: List<Pedido>, texto: String, estado: EstadoPedido?, orden: OrdenPedidos): List<Pedido> {
    val buscado = texto.trim()
    val filtrados = pedidos.filter { pedido ->
        val coincide = buscado.isEmpty() ||
            pedido.id.toString() == buscado.removePrefix("#") ||
            pedido.cliente.nombre.contains(buscado, ignoreCase = true) ||
            pedido.direccion.contains(buscado, ignoreCase = true) ||
            pedido.repartidor?.contains(buscado, ignoreCase = true) == true
        coincide && (estado == null || pedido.estado == estado)
    }
    return when (orden) {
        OrdenPedidos.RECIENTES -> filtrados.sortedByDescending { it.id }
        OrdenPedidos.ANTIGUOS -> filtrados.sortedBy { it.id }
        OrdenPedidos.TOTAL -> filtrados.sortedByDescending { it.total }
        OrdenPedidos.CLIENTE -> filtrados.sortedBy { it.cliente.nombre.lowercase() }
    }
}

fun contarPorEstado(pedidos: List<Pedido>): Map<EstadoPedido, Int> = pedidos.groupingBy { it.estado }.eachCount()

fun filtrarClientes(clientes: List<Cliente>, pedidos: List<Pedido>, texto: String, orden: OrdenClientes): List<Cliente> {
    val buscado = texto.trim()
    val filtrados = clientes.filter {
        buscado.isEmpty() || it.nombre.contains(buscado, true) || it.correo.contains(buscado, true) || it.telefono.contains(buscado)
    }
    val pedidosPorCliente = pedidos.groupingBy { it.cliente.id }.eachCount()
    return when (orden) {
        OrdenClientes.NOMBRE -> filtrados.sortedBy { it.nombre.lowercase() }
        OrdenClientes.RECIENTES -> filtrados.sortedByDescending { it.id }
        OrdenClientes.PEDIDOS -> filtrados.sortedByDescending { pedidosPorCliente[it.id] ?: 0 }
    }
}

// lo mas nuevo primero
fun filtrarActividades(actividades: List<Actividad>, texto: String, tipo: TipoActividad?, pedidoId: Int? = null): List<Actividad> {
    val buscado = texto.trim()
    return actividades.filter {
        (tipo == null || it.tipo == tipo) &&
            (pedidoId == null || it.pedidoId == pedidoId) &&
            (buscado.isEmpty() || it.descripcion.contains(buscado, true) || it.usuario.contains(buscado, true))
    }.sortedByDescending { it.id }
}
