package com.example.pizzeria.utilidades

// formato de pesos chilenos, ej: 8990 -> $8.990
fun pesos(monto: Int): String = "$" + "%,d".format(monto).replace(',', '.')
