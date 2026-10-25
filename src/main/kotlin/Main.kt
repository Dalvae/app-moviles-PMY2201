// mi primera app en kotlin: pedidos de la pizzeria por consola
// uso readlnOrNull porque devuelve null si no hay entrada, asi no se cae

fun leerTexto(
    mensaje: String,
    porDefecto: String,
): String {
    print(mensaje)
    val texto = readlnOrNull()?.trim()
    return if (texto.isNullOrEmpty()) porDefecto else texto
}

fun leerEntero(
    mensaje: String,
    porDefecto: Int,
): Int {
    print(mensaje)
    return readlnOrNull()?.trim()?.toIntOrNull() ?: porDefecto
}

// paso 2: el telefono tiene que ser de 9 digitos, si no uso uno por defecto
fun leerTelefono(): String {
    print("Telefono (9 digitos): ")
    val ingresado = readlnOrNull()?.trim()
    return if (ingresado != null && ingresado.length == 9 && ingresado.all { it.isDigit() }) {
        ingresado
    } else {
        println("  Telefono invalido, se deja como 000000000")
        "000000000"
    }
}

fun registrarCliente(): Cliente {
    println("--- Datos del cliente ---")
    val nombre = leerTexto("Nombre: ", "Sin nombre")
    val direccion = leerTexto("Direccion de entrega: ", "Sin direccion")
    val telefono = leerTelefono()
    val cliente = Cliente(nombre, direccion, telefono)
    println("Cliente registrado: ${cliente.nombre} | ${cliente.direccion} | ${cliente.telefono}")
    return cliente
}

fun mostrarMenu() {
    println()
    println("--- Menu ---")
    menuPizzas.forEachIndexed { i, p -> println("  ${i + 1}. ${p.nombrePizza.padEnd(14)} ${pesos(p.precioUnitario)}") }
}

fun elegirPizza(): Pizza {
    val opcion = leerEntero("Elige una pizza (1-${menuPizzas.size}): ", 1)
    // si pone un numero fuera del menu queda la primera
    return menuPizzas.getOrElse(opcion - 1) {
        println("  Opcion invalida, se deja ${menuPizzas.first().nombrePizza}")
        menuPizzas.first()
    }
}

// arma el carrito, si pide la misma pizza dos veces se suman en una sola linea
fun armarCarrito(): List<ItemPedido> {
    val carrito = mutableListOf<ItemPedido>()
    mostrarMenu()
    do {
        val pizza = elegirPizza()
        val cantidad = leerEntero("Cantidad de ${pizza.nombrePizza}: ", 1).coerceAtLeast(1)
        val i = carrito.indexOfFirst { it.pizza == pizza }
        if (i >= 0) {
            carrito[i] = carrito[i].copy(cantidad = carrito[i].cantidad + cantidad)
        } else {
            carrito.add(ItemPedido(pizza, cantidad))
        }
        println("  Carrito: " + carrito.joinToString(", ") { "${it.cantidad} ${it.pizza.nombrePizza}" })
        val otra = leerTexto("Agregar otra pizza? (s/n): ", "n").lowercase()
    } while (otra == "s")
    return carrito
}

fun imprimirResumen(pedido: Pedido) {
    println()
    println("========== RESUMEN DEL PEDIDO ==========")
    println("Pedido nro ${pedido.idPedido}")
    println("--- Cliente ---")
    println("Nombre:      ${pedido.cliente.nombre}")
    println("Direccion:   ${pedido.cliente.direccion}")
    println("Telefono:    ${pedido.cliente.telefono}")
    println("--- Pizzas ---")
    for (item in pedido.items) {
        println(
            "  ${item.cantidad} x ${item.pizza.nombrePizza.padEnd(
                14,
            )} ${pesos(item.pizza.precioUnitario).padStart(8)} = ${pesos(item.subtotal)}",
        )
    }
    println("--- Detalle ---")
    println("Cantidad:    ${pedido.cantidadPizzas} pizzas")
    println("Subtotal:    ${pesos(pedido.subtotal)}")
    if (pedido.tieneDescuento) {
        println(
            "Descuento:   -${pesos(pedido.descuento)} ($PORCENTAJE_DESCUENTO% por mas de $MINIMO_DESCUENTO pizzas)",
        )
    }
    println("Total:       ${pesos(pedido.totalPedido)}")
    println("Estado:      ${pedido.estadoPedido.texto}")
    println("Repartidor:  ${pedido.repartidor?.nombre ?: "sin asignar"}")
    println("========================================")
}

fun main() {
    val inventario =
        Inventario(
            mapOf(
                "masa" to 10,
                "salsa" to 10,
                "queso" to 20,
                "pepperoni" to 8,
                "tomate" to 8,
                "aceitunas" to 4,
                "pimenton" to 6,
                "champinones" to 6,
            ),
        )
    val reparto =
        Reparto(
            listOf(Repartidor("Matias"), Repartidor("Camila"), Repartidor("Joaquin", disponible = false)),
        )

    println("=== Pizzeria - registro de pedido ===")
    println("Inventario inicial:")
    inventario.mostrar()
    println()
    val cliente = registrarCliente()
    val carrito = armarCarrito()

    val pedido = Pedido((1000..9999).random(), cliente, carrito)

    // paso 4: verificar stock antes de confirmar
    println()
    if (inventario.reservar(pedido.items)) {
        println("Hay ingredientes suficientes, pedido confirmado.")
        pedido.repartidor = reparto.asignar()
        if (pedido.repartidor == null) println("No hay repartidores disponibles por ahora.")
    } else {
        pedido.estadoPedido = EstadoPedido.RECHAZADO
        println("No hay ingredientes suficientes, el pedido no se puede completar. Faltan:")
        inventario.faltantes(pedido.items).forEach { (ingrediente, falta) -> println("  $ingrediente: $falta") }
    }

    imprimirResumen(pedido)

    println()
    println("Inventario despues del pedido:")
    inventario.mostrar()
    println("Repartidores:")
    reparto.mostrar()
}
