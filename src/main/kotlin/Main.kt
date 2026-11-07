// semana 2: la misma pizzeria de la semana 1 pero con todo lo de utilidades de kotlin
// sigo usando readlnOrNull para que no se caiga si no escriben nada

const val TELEFONO_INVALIDO = "(000) 000-0000"
const val CORREO_INVALIDO = "correo@invalido.com"

fun leerTexto(
    mensaje: String,
    porDefecto: String,
): String {
    print(mensaje)
    val texto = readlnOrNull()?.trim()
    return if (texto.isNullOrEmpty()) porDefecto else texto
}

// devuelve null si lo dejan vacio (para las notas que son opcionales)
fun leerOpcional(mensaje: String): String? {
    print(mensaje)
    return readlnOrNull()?.trim()?.takeIf { it.isNotEmpty() }
}

fun leerEntero(
    mensaje: String,
    porDefecto: Int,
): Int {
    print(mensaje)
    return readlnOrNull()?.trim()?.toIntOrNull() ?: porDefecto
}

// paso 1 strings: celular chileno. el +56 9 ya va puesto en la pregunta,
// asi que basta con los 8 numeros. si igual lo escriben completo tambien sirve
fun completarTelefono(texto: String): String? {
    val numeros = texto.filter { it.isDigit() }
    val nueve =
        when {
            numeros.length == 8 -> "9$numeros"
            numeros.length == 9 && numeros.startsWith("9") -> numeros
            numeros.length == 11 && numeros.startsWith("569") -> numeros.drop(2)
            else -> return null
        }
    return "+56 ${nueve[0]} ${nueve.substring(1, 5)} ${nueve.substring(5)}"
}

// le doy 2 intentos, si sigue malo queda el valor por defecto como pide el enunciado
fun pedirTelefono(): String {
    repeat(2) {
        val texto = leerTexto("Telefono: +56 9 ", "")
        val telefono = completarTelefono(texto)
        if (telefono != null) {
            println("  -> $telefono")
            return telefono
        }
        println("  Tienen que ser 8 numeros, ej: 1234 5678")
    }
    println("  Queda $TELEFONO_INVALIDO")
    return TELEFONO_INVALIDO
}

val dominios = listOf("gmail.com", "hotmail.com", "outlook.com", "yahoo.com", "duocuc.cl", "icloud.com")

// si no ponen @ le agrego @gmail.com, y si ponen @hot o @gm lo completo con el dominio que calza
fun completarCorreo(texto: String): String {
    val correo = texto.lowercase().replace(" ", "")
    if (correo.isEmpty()) return correo
    if (!correo.contains("@")) return "$correo@gmail.com"
    val usuario = correo.substringBefore("@")
    val dominio = correo.substringAfter("@")
    if (dominio.isEmpty()) return "$usuario@gmail.com"
    val parecido = dominios.find { it.startsWith(dominio) } ?: return correo
    return "$usuario@$parecido"
}

fun pedirCorreo(): String {
    repeat(2) {
        val texto = leerTexto("Correo (sin @ queda en gmail): ", "")
        val correo = completarCorreo(texto)
        // tiene que tener algo@algo.algo, no es perfecto pero sirve
        if (Regex("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$").matches(correo)) {
            if (correo != texto.trim()) println("  -> $correo")
            return correo
        }
        println("  Ese correo no sirve, prueba de nuevo")
    }
    println("  Queda $CORREO_INVALIDO")
    return CORREO_INVALIDO
}

fun registrarCliente(): Cliente {
    println("--- Datos del cliente ---")
    val nombre = leerTexto("Nombre: ", "Sin nombre")
    val telefono = pedirTelefono()
    val correo = pedirCorreo()
    val direccion = leerTexto("Direccion de entrega: ", "Sin direccion")
    return Cliente(nombre, telefono, correo, direccion)
}

fun mostrarMenu() {
    println("--- Menu ---")
    menu.forEachIndexed { i, producto -> println("  ${i + 1}. ${producto.detallarProducto()}") }
    println("  (mas de $MINIMO_DESCUENTO pizzas = $PORCENTAJE_DESCUENTO% de descuento)")
}

// antes preguntaba "que pizza" y despues "cuantas" y se confundia todo,
// ahora pasa por cada pizza del menu y uno pone cuantas quiere (enter = ninguna)
// en la lista va una entrada por pizza, si pide 2 pepperoni van 2 entradas
fun armarCarrito(): List<Producto> {
    val carrito = mutableListOf<Producto>()
    while (carrito.isEmpty()) {
        println("--- Cuantas quieres de cada una? (enter = 0) ---")
        for (producto in menu) {
            val cantidad = leerEntero("  ${producto.nombre.padEnd(14)} ${pesos(producto.precio).padStart(7)}: ", 0)
            repeat(cantidad.coerceAtLeast(0)) { carrito.add(producto) }
        }
        if (carrito.isEmpty()) println("  No elegiste ninguna pizza, de nuevo")
    }
    if (carrito.size > MINIMO_DESCUENTO) {
        println("  Son ${carrito.size} pizzas, tienes $PORCENTAJE_DESCUENTO% de descuento")
    } else {
        val faltan = MINIMO_DESCUENTO + 1 - carrito.size
        println("  Son ${carrito.size}, con $faltan mas tendrias $PORCENTAJE_DESCUENTO% de descuento")
    }
    return carrito
}

// paso 4: con try-catch, si escriben letras o un numero negativo se pide de nuevo
fun leerCostoEnvio(): Int {
    while (true) {
        print("Costo de envio (enter = $1.500): ")
        val texto = readlnOrNull()?.trim()
        if (texto.isNullOrEmpty()) return 1500
        try {
            val costo = texto.toInt()
            if (costo < 0) throw IllegalArgumentException("El costo no puede ser negativo")
            return costo
        } catch (e: NumberFormatException) {
            println("  '$texto' no es un numero valido, escribelo sin puntos (ej: 1500)")
        } catch (e: IllegalArgumentException) {
            println("  ${e.message}, intenta de nuevo")
        }
    }
}

// paso 4 tambien: reponer stock a mano, cantidad negativa o letras se rechazan
// el ingrediente se puede escribir a medias (que -> queso, champ -> champinones)
fun reabastecer(inventario: Inventario) {
    println("--- Reponer inventario (enter para saltar) ---")
    println("  Hay: ${inventario.ingredientes().joinToString(", ")}")
    val texto = leerOpcional("Ingrediente: ")?.lowercase() ?: return
    val ingrediente = inventario.ingredientes().find { it.startsWith(texto) } ?: texto
    if (ingrediente != texto) println("  -> $ingrediente")
    print("Cantidad a agregar de $ingrediente: ")
    val cantidad = readlnOrNull()?.trim() ?: ""
    try {
        inventario.agregar(ingrediente, cantidad.toInt())
        println("  Listo, ahora hay ${inventario.cantidad(ingrediente)} de $ingrediente")
    } catch (e: NumberFormatException) {
        println("  '$cantidad' no es una cantidad valida, no se agrego nada")
    } catch (e: IllegalArgumentException) {
        println("  ${e.message}, no se agrego nada")
    }
}

// paso 5: el resumen que le queda al cliente y a la pizzeria
fun imprimirResumen(pedido: Pedido) {
    val totales = pedido.calcularTotal()
    val cliente = pedido.cliente
    println()
    println("============ RESUMEN DEL PEDIDO ${pedido.id} ============")
    println("Cliente:    ${cliente.nombre}")
    println("Telefono:   ${cliente.telefono}")
    println("Correo:     ${cliente.correo}")
    println("Direccion:  ${cliente.direccion}")
    println("--- Productos ---")
    for ((producto, cantidad) in pedido.cantidades()) {
        val linea = "${producto.nombre.padEnd(14)} ${pesos(producto.precio).padStart(8)} x $cantidad"
        println("  $linea = ${pesos(producto.precio * cantidad)}")
    }
    println("--- Totales ---")
    println("Subtotal:   ${pesos(totales.subtotal)}")
    if (totales.descuento > 0) {
        println("Descuento:  -${pesos(totales.descuento)} ($PORCENTAJE_DESCUENTO% por mas de $MINIMO_DESCUENTO pizzas)")
    } else {
        println("Descuento:  $0")
    }
    println("IVA ($PORCENTAJE_IVA%):  ${pesos(totales.impuesto)}")
    println("Envio:      ${pesos(pedido.costoEnvio)}")
    println("TOTAL:      ${pesos(totales.total)}")
    println("--- Estado ---")
    println("Estado:     ${pedido.estado.texto}")
    println("Repartidor: ${pedido.repartidor?.nombre ?: "sin asignar"}")
    println("Notas:      ${pedido.notas ?: "Sin notas"}")
    println("=================================================")
}

// paso 1 arreglos: reporte de todos los pedidos del dia con un for
fun reporteDelDia(pedidos: Array<Pedido>) {
    println()
    println("=============== PEDIDOS DEL DIA ===============")
    for (pedido in pedidos) {
        val pizzas = pedido.cantidades().entries.joinToString(", ") { "${it.value} ${it.key.nombre}" }
        println("#${pedido.id} ${pedido.cliente.nombre.padEnd(16)} ${pesos(pedido.calcularTotal().total).padStart(9)}  ${pedido.estado.texto}")
        println("      $pizzas")
    }
    val completados = pedidos.filter { it.estaCompletado() }
    val pendientes = pedidos.filter { it.estado == EstadoPedido.EN_PREPARACION }
    println("Completados (${completados.size}): ${completados.joinToString(", ") { "#${it.id}" }}")
    println("Pendientes (${pendientes.size}): ${pendientes.joinToString(", ") { "#${it.id}" }}")
    println("Vendido en el dia: ${pesos(completados.sumOf { it.calcularTotal().total })}")
}

fun main() {
    val inventario =
        Inventario(
            mapOf(
                "masa" to 12,
                "salsa" to 12,
                "queso" to 24,
                "pepperoni" to 8,
                "tomate" to 8,
                "aceitunas" to 3,
                "pimenton" to 6,
                "champinones" to 6,
            ),
        )
    val repartidores =
        listOf(
            Repartidor("Matias", "+56 9 8123 4567", 2.5),
            Repartidor("Camila", "+56 9 7765 4321", 1.2),
            Repartidor("Joaquin", "+56 9 6543 2109", 0.8, disponible = false),
        )

    // pedidos que ya habian llegado antes en el dia (para el reporte)
    val anteriores =
        listOf(
            Pedido(1001, Cliente("Valentina Rojas", "+56 9 5555 1234", "vale.rojas@gmail.com", "Los Aromos 123"), listOf(menu[0], menu[1]), estadoInicial = EstadoPedido.LISTO),
            Pedido(1002, Cliente("Benjamin Soto", TELEFONO_INVALIDO, CORREO_INVALIDO, "Av. Grecia 456"), listOf(menu[2]), notas = "sin aceitunas", estadoInicial = EstadoPedido.EN_CAMINO),
            Pedido(1003, Cliente("Fernanda Diaz", "+56 9 4444 9876", "fer.diaz@outlook.com", "Pasaje 7 #89"), listOf(menu[3], menu[3], menu[0], menu[1])),
        )

    println("=== Pizzeria - semana 2 ===")
    println("Inventario al abrir:")
    inventario.mostrar()
    println()
    mostrarMenu()
    println()

    val cliente = registrarCliente()
    val carrito = armarCarrito()
    val notas = leerOpcional("Notas para el pedido (enter si no hay): ")
    val envio = leerCostoEnvio()
    val pedido = Pedido(1004, cliente, carrito, notas, envio)

    println()
    if (inventario.hayStockPara(pedido.productos)) {
        inventario.reservar(pedido.productos)
        pedido.cambiarEstado(EstadoPedido.LISTO)
        val repartidor = repartidorMasCercano(repartidores)
        if (repartidor != null) {
            println("  Se asigna a ${repartidor.nombre} que esta a ${repartidor.distanciaKm} km")
            repartidor.tomarPedido(pedido)
        } else {
            println("  No hay repartidores libres, queda listo en el local")
        }
    } else {
        pedido.cambiarEstado(EstadoPedido.RECHAZADO)
    }

    // let: solo se manda la confirmacion si el correo es valido
    cliente.correo.takeIf { it != CORREO_INVALIDO }?.let {
        println("  Confirmacion enviada a $it")
    } ?: println("  No se envio confirmacion porque el correo no es valido")

    imprimirResumen(pedido)

    val delDia = arrayOf(*anteriores.toTypedArray(), pedido)
    reporteDelDia(delDia)

    // el repartidor vuelve y entrega
    println()
    pedido.repartidor?.let { it.entregarPedido(pedido) }

    // paso 2: lote para la tarde, si no alcanza el stock salta la excepcion
    println()
    println("--- Lote para la tarde: 3 Cuatro Quesos ---")
    try {
        val usado = inventario.prepararLote(menu[1].ingredientes, 3)
        println("  Se uso: " + usado.entries.joinToString(", ") { "${it.value} de ${it.key}" })
    } catch (e: IllegalStateException) {
        println("  ${e.message}")
    }

    println()
    reabastecer(inventario)

    println()
    println("Inventario al cierre:")
    inventario.mostrar()
    println("Repartidores:")
    repartidores.forEach { println("  ${it.describir()}") }
}
