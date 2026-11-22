package com.example.pizzeria.datos

import java.util.Objects

data class Cliente(
    val nombre: String,
    val correo: String,
    val telefono: String,
) {
    // mismo nombre y correo = mismo cliente, el telefono puede cambiar
    override fun equals(other: Any?): Boolean {
        if (other is Cliente) {
            return nombre.equals(other.nombre, ignoreCase = true) && correo.equals(other.correo, ignoreCase = true)
        }
        return false
    }

    override fun hashCode(): Int = Objects.hash(nombre.lowercase(), correo.lowercase())
}
