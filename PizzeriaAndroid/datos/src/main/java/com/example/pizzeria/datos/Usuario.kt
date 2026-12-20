package com.example.pizzeria.datos

enum class Rol(val texto: String) {
    ADMIN("Administrador"),
    PERSONAL("Personal"),
    CLIENTE("Cliente"),
}

data class Usuario(
    val nombre: String,
    val rol: Rol,
    val clienteId: Int? = null,
) {
    val esPersonal: Boolean get() = rol != Rol.CLIENTE
}
