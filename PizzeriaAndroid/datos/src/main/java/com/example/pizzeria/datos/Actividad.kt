package com.example.pizzeria.datos

import java.time.LocalDateTime

enum class TipoActividad(val texto: String) {
    SESION("Sesion"),
    CLIENTE("Cliente"),
    PEDIDO("Pedido"),
    ESTADO("Estado"),
    REPARTO("Reparto"),
    AVISO("Aviso"),
    NOTA("Nota"),
    ERROR("Error"),
}

data class Actividad(
    val id: Int,
    val tipo: TipoActividad,
    val descripcion: String,
    val usuario: String,
    val momento: LocalDateTime = LocalDateTime.now(),
    val pedidoId: Int? = null,
    val clienteId: Int? = null,
)

enum class TipoAviso { ESTADO, PROXIMO, PROMOCION, RECORDATORIO, CUENTA }

// lo que la app tiene que mostrar como notificacion
data class Aviso(
    val tipo: TipoAviso,
    val titulo: String,
    val texto: String,
    val pedidoId: Int? = null,
    val clienteId: Int? = null,
    val estado: EstadoPedido? = null,
)
