// mi primera app en kotlin: pedidos de la pizzeria por consola
// uso readlnOrNull porque readLine ya sale como deprecated, devuelve null si no hay nada

fun main() {
    // paso 1: variables (val si no cambia, var si cambia)
    val repartidores = listOf("Matias", "Camila", "Joaquin")
    val ingredientesPorPizza = 2
    val idPedido: Int = (1000..9999).random()

    var nombre: String
    var direccion: String
    var telefono: String

    var nombrePizza: String
    var precioUnitario: Double
    var ingredientesDisponibles: Int = 20

    var cantidadPizzas: Int
    var totalPedido: Double
    var estadoPedido: String = "Preparacion"

    println("=== Pizzeria - registro de pedido ===")

    // paso 2: entrada de datos del cliente
    print("Nombre del cliente: ")
    nombre = readlnOrNull()?.trim() ?: ""
    if (nombre.isEmpty()) nombre = "Sin nombre"

    print("Direccion de entrega: ")
    direccion = readlnOrNull()?.trim() ?: ""
    if (direccion.isEmpty()) direccion = "Sin direccion"

    print("Telefono (9 digitos): ")
    val telefonoIngresado: String? = readlnOrNull()
    // si viene null, vacio o con letras uso un valor por defecto
    telefono = if (telefonoIngresado != null && telefonoIngresado.length == 9 && telefonoIngresado.all { it.isDigit() }) {
        telefonoIngresado
    } else {
        println("Telefono invalido, se deja como 000000000")
        "000000000"
    }

    println()
    println("Cliente registrado: $nombre | $direccion | $telefono")
    println()

    // datos de la pizza y del pedido
    print("Nombre de la pizza (ej: Pepperoni): ")
    nombrePizza = readlnOrNull()?.trim() ?: ""
    if (nombrePizza.isEmpty()) nombrePizza = "Pepperoni"

    print("Precio unitario: ")
    // toDoubleOrNull devuelve null si no es numero, asi no se cae
    precioUnitario = readlnOrNull()?.toDoubleOrNull() ?: 8000.0

    print("Cantidad de pizzas: ")
    cantidadPizzas = readlnOrNull()?.toIntOrNull() ?: 1
    if (cantidadPizzas < 1) cantidadPizzas = 1

    // paso 3: total con descuento, el if lo hice como expresion como en la guia
    val subtotal = precioUnitario * cantidadPizzas
    totalPedido = if (cantidadPizzas > 3) subtotal * 0.90 else subtotal

    // paso 4: verificar stock
    val ingredientesNecesarios = cantidadPizzas * ingredientesPorPizza
    println()
    println("Ingredientes necesarios: $ingredientesNecesarios (disponibles: $ingredientesDisponibles)")

    val hayStock = ingredientesDisponibles >= ingredientesNecesarios
    val mensajeStock = if (hayStock) {
        ingredientesDisponibles -= ingredientesNecesarios
        "Pedido confirmado, quedan $ingredientesDisponibles ingredientes"
    } else {
        "No hay ingredientes suficientes, el pedido no se puede completar"
    }
    println(mensajeStock)

    if (!hayStock) {
        estadoPedido = "Rechazado"
        println("Estado del pedido: $estadoPedido")
        return
    }

    // asigno repartidor segun el id del pedido (simple)
    val repartidorAsignado = repartidores[idPedido % repartidores.size]

    // paso 6 y 7: resumen
    println()
    println("========== RESUMEN DEL PEDIDO ==========")
    println("Pedido nro $idPedido")
    println("--- Cliente ---")
    println("Nombre:    $nombre")
    println("Direccion: $direccion")
    println("Telefono:  $telefono")
    println("--- Pizza ---")
    println("Nombre:    $nombrePizza")
    println("Precio:    $$precioUnitario")
    println("--- Detalle ---")
    println("Cantidad:    $cantidadPizzas")
    println("Total:       $$totalPedido" + if (cantidadPizzas > 3) " (con 10% de descuento)" else "")
    println("Estado:      $estadoPedido")
    println("Repartidor:  $repartidorAsignado")
    println("========================================")
}
