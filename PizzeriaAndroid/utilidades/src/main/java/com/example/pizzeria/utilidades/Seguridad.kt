package com.example.pizzeria.utilidades

import java.security.MessageDigest

// las claves no se guardan tal cual, se guarda el sha-256 de la sal + la clave
fun hashClave(clave: String, sal: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest("$sal:$clave".toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}

// v****@gmail.com
fun ocultarCorreo(correo: String): String {
    val (nombre, dominio) = correo.split("@").let { it[0] to it.getOrElse(1) { "" } }
    return nombre.take(1) + "*".repeat((nombre.length - 1).coerceAtLeast(3)) + "@" + dominio
}
