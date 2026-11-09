import java.time.LocalDate
import kotlin.system.exitProcess

val REGEX_CORREO = Regex("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")

fun correoValido(texto: String): Boolean = REGEX_CORREO.matches(texto.trim())

// telefonos chilenos son 9 numeros. si parte con 9 es celular, si no es fijo y los 2 primeros son el prefijo de la zona
fun formatearTelefono(texto: String): String? {
    var numeros = texto.replace(Regex("[^0-9]"), "")
    if (numeros.length == 11 && numeros.startsWith("56")) numeros = numeros.drop(2)
    if (numeros.length != 9) return null
    if (numeros.startsWith("9")) {
        return "+56 (9) ${numeros.substring(1, 5)}-${numeros.substring(5)}"
    }
    return "+56 (${numeros.take(2)}) ${numeros.substring(2, 5)}-${numeros.substring(5)}"
}

val PROMO_DESDE: LocalDate = LocalDate.of(2026, 11, 1)
val PROMO_HASTA: LocalDate = LocalDate.of(2026, 11, 15)
val PERIODO_PROMO = PROMO_DESDE..PROMO_HASTA
const val DESCUENTO_PERIODO = 10

fun enPromocion(fecha: LocalDate): Boolean = fecha in PERIODO_PROMO

val CANTIDAD_PERMITIDA = 1..100

fun cantidadValida(cantidad: Int): Boolean = cantidad in CANTIDAD_PERMITIDA

fun leerTexto(mensaje: String): String {
    print(mensaje)
    val texto = readlnOrNull()
    if (texto == null) {
        println()
        println("Chao!")
        exitProcess(0)
    }
    return texto.trim()
}

fun leerEntero(mensaje: String, porDefecto: Int? = null): Int {
    while (true) {
        val texto = leerTexto(mensaje)
        if (texto.isEmpty() && porDefecto != null) return porDefecto
        val numero = texto.toIntOrNull()
        if (numero != null) return numero
        println("  '$texto' no es un numero")
    }
}

// enter = hoy, se puede poner otra fecha para probar la promo
fun pedirFecha(): LocalDate {
    while (true) {
        val texto = leerTexto("Fecha del pedido (enter = hoy, o AAAA-MM-DD): ")
        if (texto.isEmpty()) return LocalDate.now()
        try {
            return LocalDate.parse(texto)
        } catch (e: java.time.format.DateTimeParseException) {
            println("  '$texto' no es una fecha, ej: 2026-11-10")
        }
    }
}

fun pedirCorreo(): String {
    while (true) {
        val texto = leerTexto("Correo: ")
        if (correoValido(texto)) return texto.lowercase()
        println("  '$texto' no tiene formato de correo (nombre@dominio.com), escribelo de nuevo")
    }
}

fun pedirTelefono(): String {
    while (true) {
        val texto = leerTexto("Telefono (celular o fijo, ej: 912345678 o 652671234): ")
        val telefono = formatearTelefono(texto)
        if (telefono != null) {
            println("  -> $telefono")
            return telefono
        }
        println("  '$texto' no es un telefono valido, tienen que ser 9 numeros (con o sin el +56)")
    }
}

fun pedirCantidad(producto: Producto): Int {
    while (true) {
        val texto = leerTexto("Cuantas ${producto.nombre} (${CANTIDAD_PERMITIDA.first}-${CANTIDAD_PERMITIDA.last}): ")
        val cantidad = texto.toIntOrNull()
        if (cantidad != null && cantidadValida(cantidad)) return cantidad
        println("  '$texto' no sirve, tiene que ser un numero entre ${CANTIDAD_PERMITIDA.first} y ${CANTIDAD_PERMITIDA.last}")
    }
}
