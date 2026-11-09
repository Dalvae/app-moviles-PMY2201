fun main() {
    val pizzeria = Pizzeria()
    println("=== Pizzeria ===")
    while (true) {
        println()
        println("1. Registrar cliente   2. Nuevo pedido   3. Combinar pedidos   4. Pedidos del dia")
        println("5. Promociones         6. Inventario     7. Resumen del dia    8. Cargar datos de prueba")
        println("9. Estructura del sistema                0. Salir")
        when (leerEntero("Opcion: ")) {
            1 -> pizzeria.registrarCliente()
            2 -> pizzeria.nuevoPedido()
            3 -> pizzeria.combinarPedidos()
            4 -> pizzeria.listarPedidos()
            5 -> pizzeria.verPromociones()
            6 -> pizzeria.verInventarioYClientes()
            7 -> pizzeria.resumenDelDia()
            8 -> pizzeria.cargarDatosDePrueba()
            9 -> pizzeria.estructuraDelSistema()
            0 -> {
                println("Chao!")
                return
            }
            else -> println("  Esa opcion no existe")
        }
    }
}
