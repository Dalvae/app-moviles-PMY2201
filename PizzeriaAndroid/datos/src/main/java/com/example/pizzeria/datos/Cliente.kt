package com.example.pizzeria.datos

data class Cliente(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val direccion: String = "",
    val preferencias: String = "",
    val id: Int = 0, // lo pone el servidor al guardar
) {
    // el correo no se repite, con eso se sabe si ya estaba registrado
    fun mismoCorreo(otro: Cliente): Boolean = correo.equals(otro.correo, ignoreCase = true)
}
