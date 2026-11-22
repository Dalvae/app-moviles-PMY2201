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

val CANTIDAD_PERMITIDA = 1..100

fun cantidadValida(cantidad: Int): Boolean = cantidad in CANTIDAD_PERMITIDA
