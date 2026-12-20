package com.example.pizzeria.servicios

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.example.pizzeria.MainActivity
import com.example.pizzeria.datos.Aviso
import com.example.pizzeria.datos.EstadoPedido
import com.example.pizzeria.datos.TipoAviso

// arma las notificaciones de android a partir de los avisos de la pizzeria
object Avisos {
    const val CANAL_PEDIDOS = "seguimiento_pedidos"
    const val CANAL_PROMOS = "promociones"
    const val CANAL_RECORDATORIOS = "recordatorios"
    const val CANAL_CUENTA = "cuenta"

    // un id por pedido y tipo, asi "en camino" se reemplaza en vez de amontonarse
    fun idEnCamino(pedido: Int) = 100 + pedido
    private fun idEntregado(pedido: Int) = 200 + pedido
    private fun idProximo(pedido: Int) = 300 + pedido
    private fun idRecordatorio(pedido: Int) = 400 + pedido

    fun crearCanales(context: Context) {
        val canales = listOf(
            NotificationChannel(CANAL_PEDIDOS, "Estado de los pedidos", NotificationManager.IMPORTANCE_HIGH),
            NotificationChannel(CANAL_PROMOS, "Promociones", NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(CANAL_RECORDATORIOS, "Recordatorios del personal", NotificationManager.IMPORTANCE_HIGH),
            NotificationChannel(CANAL_CUENTA, "Cuenta y seguridad", NotificationManager.IMPORTANCE_HIGH),
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannels(canales)
    }

    fun mostrar(context: Context, aviso: Aviso) {
        val pedido = aviso.pedidoId ?: 0
        val (canal, id, icono) = when (aviso.tipo) {
            TipoAviso.ESTADO -> Triple(
                CANAL_PEDIDOS,
                if (aviso.estado == EstadoPedido.EN_CAMINO) idEnCamino(pedido) else idEntregado(pedido),
                if (aviso.estado == EstadoPedido.EN_CAMINO) android.R.drawable.ic_menu_send else android.R.drawable.ic_dialog_info
            )
            TipoAviso.PROXIMO -> Triple(CANAL_PEDIDOS, idProximo(pedido), android.R.drawable.ic_dialog_map)
            TipoAviso.PROMOCION -> Triple(CANAL_PROMOS, 500 + (aviso.clienteId ?: 0), android.R.drawable.btn_star_big_on)
            TipoAviso.RECORDATORIO -> Triple(CANAL_RECORDATORIOS, idRecordatorio(pedido), android.R.drawable.ic_lock_idle_alarm)
            TipoAviso.CUENTA -> Triple(CANAL_CUENTA, 600, android.R.drawable.ic_lock_lock)
        }
        val avisos = context.getSystemService(NotificationManager::class.java)
        // si ya se despacho o cancelo, el recordatorio de ese pedido sobra
        if (aviso.estado != null) avisos.cancel(idRecordatorio(pedido))
        if (aviso.estado == EstadoPedido.ENTREGADO || aviso.estado == EstadoPedido.CANCELADO) {
            avisos.cancel(idEnCamino(pedido))
            avisos.cancel(idProximo(pedido))
        }
        // si el usuario no dio permiso no se muestra, pero el aviso igual queda en el registro
        if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        try {
            avisos.notify(id, construir(context, canal, aviso.titulo, aviso.texto, icono).build())
        } catch (e: SecurityException) {
            // se quito el permiso justo en ese momento
        }
    }

    fun construir(context: Context, canal: String, titulo: String, texto: String, icono: Int): Notification.Builder {
        val abrir = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(context, canal)
            .setSmallIcon(icono)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(Notification.BigTextStyle().bigText(texto))
            .setContentIntent(abrir)
            .setAutoCancel(true)
    }
}
