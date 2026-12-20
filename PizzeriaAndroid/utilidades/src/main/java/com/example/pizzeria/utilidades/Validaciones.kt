package com.example.pizzeria.utilidades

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

// devuelve el problema de la direccion o null si esta bien, asi el formulario lo muestra mientras se escribe
fun errorDireccion(texto: String): String? {
    val limpio = texto.trim()
    if (limpio.length < 5) return "Escribe la calle y el numero"
    if (!limpio.any { it.isLetter() }) return "Falta el nombre de la calle"
    if (!limpio.any { it.isDigit() }) return "Falta el numero de la casa o depto"
    return null
}

val CANTIDAD_PERMITIDA = 1..100

fun cantidadValida(cantidad: Int): Boolean = cantidad in CANTIDAD_PERMITIDA

const val LARGO_MINIMO_CLAVE = 6

fun errorClave(clave: String): String? {
    if (clave.length < LARGO_MINIMO_CLAVE) return "La clave tiene que tener al menos $LARGO_MINIMO_CLAVE caracteres"
    if (!clave.any { it.isLetter() } || !clave.any { it.isDigit() }) return "La clave tiene que tener letras y numeros"
    return null
}

// las de abajo devuelven el error de cada campo o null, para mostrarlo debajo del campo en el formulario
fun errorNombre(texto: String): String? {
    val limpio = texto.trim()
    if (limpio.isEmpty()) return "Falta el nombre"
    if (limpio.length < 3) return "El nombre es muy corto"
    if (!limpio.all { it.isLetter() || it == ' ' || it == '\'' || it == '-' }) return "El nombre solo puede tener letras"
    return null
}

fun errorCorreo(texto: String): String? {
    if (texto.isBlank()) return "Falta el correo"
    if (!correoValido(texto)) return "El correo no tiene formato nombre@dominio.com"
    return null
}

fun errorTelefono(texto: String): String? {
    if (texto.isBlank()) return "Falta el telefono"
    if (formatearTelefono(texto) == null) return "El telefono tiene que tener 9 numeros"
    return null
}
