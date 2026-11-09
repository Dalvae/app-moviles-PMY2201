import java.time.LocalDate

class Pizzeria {
    val menu = Menu()
    val inventario =
        Inventario(
            mapOf(
                "masa" to 20,
                "salsa" to 20,
                "queso" to 40,
                "pepperoni" to 10,
                "tomate" to 10,
                "aceitunas" to 5,
                "pimenton" to 6,
                "champinones" to 6,
                "bebida" to 12,
            ),
        )
    val clientes = RegistroClientes()
    val pedidos = mutableListOf<Pedido>()

    // --- 1. clientes ---

    fun registrarCliente(): Cliente {
        println("--- Nuevo cliente ---")
        val nombre = leerTexto("Nombre: ").ifEmpty { "Sin nombre" }
        val correo = pedirCorreo()
        val telefono = pedirTelefono()
        return clientes.registrar(Cliente(nombre, correo, telefono))
    }

    private fun elegirCliente(): Cliente? {
        if (clientes.cantidad == 0) {
            println("No hay clientes registrados, registremos uno")
            return registrarCliente()
        }
        println("Cliente del pedido:")
        clientes.todos.forEachIndexed { i, c -> println("  ${i + 1}. $c") }
        println("  0. Registrar uno nuevo")
        val opcion = leerEntero("Opcion: ")
        if (opcion == 0) return registrarCliente()
        val cliente = clientes.todos.getOrNull(opcion - 1)
        if (cliente == null) println("  No existe esa opcion")
        return cliente
    }

    // --- 2. pedidos ---

    private fun mostrarMenu() {
        println("Menu:")
        menu.todo.forEachIndexed { i, p ->
            val marca = if (p.enPromocion) "  <- promo ${p.descuento}%" else ""
            println("  ${i + 1}. $p$marca")
        }
    }

    fun nuevoPedido() {
        println("--- Nuevo pedido ---")
        val cliente = elegirCliente() ?: return
        val fecha = pedirFecha()
        if (enPromocion(fecha)) {
            println("  $fecha cae dentro de la promocion ($PROMO_DESDE al $PROMO_HASTA): $DESCUENTO_PERIODO% de descuento")
        }

        mostrarMenu()
        val productos = mutableListOf<Producto>()
        while (true) {
            val opcion = leerEntero("Producto (1-${menu.todo.size}, 0 para terminar): ")
            if (opcion == 0) break
            val producto = menu.todo.getOrNull(opcion - 1)
            if (producto == null) {
                println("  No existe esa opcion")
                continue
            }
            repeat(pedirCantidad(producto)) { productos.add(producto) }
            println("  Llevas ${productos.size} productos")
        }
        if (productos.isEmpty()) {
            println("  Pedido vacio, no se guarda")
            return
        }

        val pedido = Pedido(cliente, productos, fecha)
        if (!inventario.reservar(productos)) {
            println("  No se pudo tomar el pedido")
            return
        }
        pedidos.add(pedido)
        pedido.resumen("Pedido #${pedidos.size}")
    }

    fun listarPedidos() {
        if (pedidos.isEmpty()) {
            println("Todavia no hay pedidos")
            return
        }
        println("Pedidos del dia:")
        pedidos.forEachIndexed { i, pedido ->
            val (cliente, productos, total) = pedido
            val combinado = if (pedido.esCombinado) "  (combinado)" else ""
            println("  ${i + 1}. ${cliente.nombre.padEnd(16)} ${productos.size} productos  ${pesos(total).padStart(9)}  ${pedido.fecha}$combinado")
        }
    }

    // un cliente pidio dos veces y quiere que le llegue junto: pedido1 + pedido2
    fun combinarPedidos() {
        println("--- Combinar pedidos ---")
        if (pedidos.size < 2) {
            println("Se necesitan al menos 2 pedidos")
            return
        }
        listarPedidos()
        val primero = pedidos.getOrNull(leerEntero("Primer pedido: ") - 1)
        val segundo = pedidos.getOrNull(leerEntero("Segundo pedido: ") - 1)
        if (primero == null || segundo == null || primero === segundo) {
            println("  Elige dos pedidos distintos de la lista")
            return
        }
        if (primero.cliente != segundo.cliente) {
            println("  Son de clientes distintos (${primero.cliente.nombre} y ${segundo.cliente.nombre}), no se pueden juntar")
            return
        }
        val combinado = primero + segundo
        pedidos.remove(primero)
        pedidos.remove(segundo)
        pedidos.add(combinado)
        println("  Listo, quedaron como uno solo:")
        combinado.resumen("Pedido #${pedidos.size}")
    }

    // --- 3. consultas ---

    fun verPromociones() {
        println("Productos en promocion (los que tienen @Promocionable en el Menu, leidos con reflection):")
        for ((producto, descuento) in menu.leerPromociones()) {
            println("  - ${producto.nombre}: $descuento% de descuento")
        }
        println("Ademas del $PROMO_DESDE al $PROMO_HASTA todo pedido tiene $DESCUENTO_PERIODO% extra")
    }

    fun verInventarioYClientes() {
        println("Inventario:")
        inventario.mostrar()
        println("Clientes registrados (${clientes.cantidad}):")
        clientes.listar()
    }

    // --- 4. resumen del dia ---

    fun resumenDelDia() {
        println("================ RESUMEN DEL DIA ${LocalDate.now()} ================")
        if (pedidos.isEmpty()) {
            println("No hubo pedidos")
            return
        }

        println()
        println("1) PEDIDOS (${pedidos.size})")
        pedidos.forEachIndexed { i, pedido -> pedido.resumen("Pedido #${i + 1}") }

        println()
        println("2) PEDIDOS COMBINADOS CON EL OPERADOR +")
        val combinados = pedidos.filter { it.esCombinado }
        if (combinados.isEmpty()) println("  ninguno (se juntan con la opcion 3)")
        for (pedido in combinados) {
            println("  Pedido #${pedidos.indexOf(pedido) + 1}: ${pedido.pedidosUnidos} pedidos de ${pedido.cliente.nombre} en uno, ${pedido.productos.size} productos, total ${pesos(pedido.total)}")
        }

        println()
        println("3) CLIENTES QUE COMPRARON (desestructurados en nombre, correo y telefono)")
        // set para que cada cliente salga una vez aunque tenga varios pedidos
        for (cliente in pedidos.map { it.cliente }.toSet()) {
            val (nombre, correo, telefono) = cliente
            println("  $nombre | $correo | $telefono")
        }

        println()
        println("4) PRODUCTOS PROMOCIONABLES (@Promocionable)")
        for ((producto, descuento) in menu.leerPromociones()) {
            val vendidos = pedidos.sumOf { pedido -> pedido.productos.count { it == producto } }
            println("  ${producto.nombre.padEnd(14)} $descuento% dcto   vendidos hoy: $vendidos")
        }

        println()
        println("5) VALIDACION DE IGUALDAD (equals y hashCode)")
        println("  Clientes: ${clientes.cantidad} registrados, ${clientes.duplicadosRechazados} intentos repetidos rechazados (mismo nombre y correo)")
        val vendidos = pedidos.flatMap { it.productos }
        println("  Productos: ${vendidos.size} unidades vendidas, ${vendidos.toSet().size} productos distintos (mismo nombre y categoria)")
        val otraPepperoni: Producto = Pizza("PEPPERONI", 1, emptyMap())
        val pepperoni: Producto = menu.pepperoni
        println("  Pepperoni == Pizza(\"PEPPERONI\", precio 1): ${pepperoni == otraPepperoni}")
        println("  Pepperoni == Napolitana: ${pepperoni == menu.napolitana}")

        println()
        println("6) TOTALES")
        println("  Descuentos entregados: ${pesos(pedidos.sumOf { it.descuentoProductos + it.descuentoFecha })}")
        println("  TOTAL VENDIDO: ${pesos(pedidos.sumOf { it.total })}")
        println("  Inventario que queda:")
        inventario.mostrar()
    }

    fun estructuraDelSistema() {
        println("Estructura de las clases del sistema:")
        describirClase(Cliente::class)
        describirClase(Producto::class)
        describirClase(Pedido::class)
    }

    fun cargarDatosDePrueba() {
        println("--- Cargando datos de prueba ---")
        val vale = clientes.registrar(Cliente("Valentina Rojas", "vale.rojas@gmail.com", "+56 (9) 5555-1234"))
        val benja = clientes.registrar(Cliente("Benjamin Soto", "benja.soto@duocuc.cl", "+56 (9) 4444-9876"))
        // este viene repetido a proposito (mismo nombre y correo, distinto telefono)
        clientes.registrar(Cliente("valentina rojas", "VALE.ROJAS@gmail.com", "+56 (9) 0000-0000"))

        val datos =
            listOf(
                Pedido(vale, listOf(menu.pepperoni, menu.pepperoni, menu.bebida), LocalDate.of(2026, 11, 10)),
                Pedido(vale, listOf(menu.napolitana, menu.quesoExtra), LocalDate.of(2026, 11, 10)),
                Pedido(benja, listOf(menu.cuatroQuesos, menu.vegetariana), LocalDate.of(2026, 11, 20)),
            )
        for (pedido in datos) {
            if (inventario.reservar(pedido.productos)) pedidos.add(pedido)
        }
        println("  ${clientes.cantidad} clientes y ${pedidos.size} pedidos cargados")
        listarPedidos()
    }
}
