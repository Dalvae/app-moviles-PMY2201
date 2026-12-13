package com.example.pizzeria

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.example.pizzeria.datos.EstadoPedido
import com.example.pizzeria.datos.PizzeriaCompartida
import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.pesos
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// avisa al cliente cuando el pedido sale y cuando llega, aunque la app quede en segundo plano
class SeguimientoPedidoService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val pizzeria = PizzeriaCompartida.pizzeria
    private var enCurso = 0

    override fun onCreate() {
        super.onCreate()
        val canal = NotificationChannel(CANAL, "Seguimiento de pedidos", NotificationManager.IMPORTANCE_HIGH)
        getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val id = intent?.getIntExtra(EXTRA_PEDIDO, 0) ?: 0
        val pedido = pizzeria.pedido(id)
        val detalle = pedido?.let { "${it.repartidor} lleva el pedido de ${it.cliente.nombre} a ${it.direccion}" } ?: ""

        // hay que llamarlo al tiro, si no android cierra la app
        ServiceCompat.startForeground(
            this,
            ID_BASE + id,
            notificacion(id, "Pedido #$id en camino", detalle, android.R.drawable.ic_menu_send)
                .setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
                .build(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
        enCurso++

        scope.launch {
            // lo que se demora el repartidor, alcanza para salir de la app y ver que igual llega el aviso
            delay(TIEMPO_ENTREGA)
            try {
                val entregado = pizzeria.cambiarEstado(id, EstadoPedido.ENTREGADO)
                if (entregado != null) {
                    val aviso = notificacion(
                        id,
                        "Pedido #$id entregado",
                        "${entregado.cliente.nombre} recibio su pedido. Total ${pesos(entregado.total)}",
                        android.R.drawable.ic_dialog_info
                    ).build()
                    val avisos = getSystemService(NotificationManager::class.java)
                    avisos.notify(ID_ENTREGA + id, aviso)
                    avisos.cancel(ID_BASE + id)
                }
            } catch (e: DatoInvalidoException) {
                // se cerro la sesion mientras iba en camino
            }
            enCurso--
            if (enCurso == 0) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun notificacion(id: Int, titulo: String, texto: String, icono: Int): Notification.Builder {
        val abrirPedidos = PendingIntent.getActivity(
            this, id, Intent(this, PedidosActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CANAL)
            .setSmallIcon(icono)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(Notification.BigTextStyle().bigText(texto))
            .setContentIntent(abrirPedidos)
            .setAutoCancel(true)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_PEDIDO = "com.example.pizzeria.extra.PEDIDO"
        private const val CANAL = "seguimiento_pedidos"
        private const val ID_BASE = 100
        private const val ID_ENTREGA = 200
        private const val TIEMPO_ENTREGA = 12_000L
    }
}
