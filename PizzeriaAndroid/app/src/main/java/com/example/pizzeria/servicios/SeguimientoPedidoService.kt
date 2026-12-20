package com.example.pizzeria.servicios

import android.app.Notification
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.example.pizzeria.datos.AVISO_PROXIMO
import com.example.pizzeria.datos.PizzeriaCompartida
import com.example.pizzeria.datos.TIEMPO_ENTREGA
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// simula el viaje del repartidor aunque la app quede en segundo plano: avisa cuando esta por llegar y lo marca entregado
class SeguimientoPedidoService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val pizzeria = PizzeriaCompartida.pizzeria
    private var enCurso = 0

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val id = intent?.getIntExtra(EXTRA_PEDIDO, 0) ?: 0
        enCurso++
        // hay que llamarlo al tiro, si no android cierra la app
        ServiceCompat.startForeground(this, ID_SEGUIMIENTO, notificacionSeguimiento(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)

        scope.launch {
            delay(AVISO_PROXIMO)
            pizzeria.avisarProximo(id)
            delay(TIEMPO_ENTREGA - AVISO_PROXIMO)
            // si ya lo habian marcado entregado a mano no hace nada
            pizzeria.confirmarEntrega(id)
            enCurso--
            if (enCurso == 0) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            } else {
                getSystemService(NotificationManager::class.java).notify(ID_SEGUIMIENTO, notificacionSeguimiento())
            }
        }
        return START_NOT_STICKY
    }

    private fun notificacionSeguimiento(): Notification =
        Avisos.construir(this, Avisos.CANAL_PEDIDOS, "Seguimiento de repartos", "$enCurso pedidos en camino", android.R.drawable.ic_menu_send)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
            .build()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_PEDIDO = "com.example.pizzeria.extra.PEDIDO"
        private const val ID_SEGUIMIENTO = 99
    }
}
