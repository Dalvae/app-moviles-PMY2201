package com.example.pizzeria.datos

import java.util.Objects

enum class Categoria(val texto: String) {
    PIZZA("Pizza"),
    BEBIDA("Bebida"),
    INGREDIENTE("Ingrediente extra"),
}

open class Producto(
    val nombre: String,
    val precio: Int,
    val categoria: Categoria,
    val descuento: Int = 0,
) {
    val enPromocion: Boolean get() = descuento > 0

    // el precio no importa, sigue siendo la misma pizza
    override fun equals(other: Any?): Boolean {
        if (other is Producto) {
            return nombre.equals(other.nombre, ignoreCase = true) && categoria == other.categoria
        }
        return false
    }

    override fun hashCode(): Int = Objects.hash(nombre.lowercase(), categoria)
}

class Pizza(nombre: String, precio: Int, val ingredientes: List<String>, descuento: Int = 0) : Producto(nombre, precio, Categoria.PIZZA, descuento)

class Bebida(nombre: String, precio: Int, val litros: Double) : Producto(nombre, precio, Categoria.BEBIDA)

class IngredienteExtra(nombre: String, precio: Int, descuento: Int = 0) : Producto(nombre, precio, Categoria.INGREDIENTE, descuento)

class Menu {
    val pepperoni = Pizza("Pepperoni", 8990, listOf("Salsa de tomate", "Mozzarella", "Pepperoni"), descuento = 20)
    val cuatroQuesos = Pizza("Cuatro Quesos", 9990, listOf("Mozzarella", "Parmesano", "Gouda", "Azul"))
    val napolitana = Pizza("Napolitana", 8490, listOf("Salsa de tomate", "Mozzarella", "Tomate", "Oregano"), descuento = 15)
    val vegetariana = Pizza("Vegetariana", 8790, listOf("Salsa de tomate", "Mozzarella", "Pimenton", "Champinon", "Aceituna"))
    val bebida = Bebida("Bebida 1.5 L", 2490, 1.5)
    val quesoExtra = IngredienteExtra("Queso extra", 1500, descuento = 50)

    val todo: List<Producto> = listOf(pepperoni, cuatroQuesos, napolitana, vegetariana, bebida, quesoExtra)

    val promociones: List<Producto> get() = todo.filter { it.enPromocion }
}
