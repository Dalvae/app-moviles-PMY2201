package com.example.pizzeria.datos

data class Resumen(
    val clientes: Int,
    val pedidos: Int,
    val totalVendido: Int,
    val ultimoCliente: String?,
    val masPedido: String?,
)
