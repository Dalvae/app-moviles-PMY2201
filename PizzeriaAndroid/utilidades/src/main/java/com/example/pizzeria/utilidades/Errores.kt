package com.example.pizzeria.utilidades

open class DatoInvalidoException(mensaje: String) : Exception(mensaje)

class SesionExpiradaException : DatoInvalidoException("La sesion expiro, vuelve a ingresar")

// corre el bloque y si algun dato venia malo devuelve el mensaje, asi la app no se cae
fun intentar(bloque: () -> Unit): String? {
    try {
        bloque()
        return null
    } catch (e: DatoInvalidoException) {
        return e.message
    }
}
