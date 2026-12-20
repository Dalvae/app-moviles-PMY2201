package com.example.pizzeria.servicios

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import com.example.pizzeria.datos.PizzeriaCompartida

// escucha los cambios de red: cuando se conecta a wifi avisa y sincroniza los pedidos
class RedWifiReceiver(private val alConectarWifi: () -> Unit = {}) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // al registrarlo android manda el estado actual, eso no es un cambio
        if (isInitialStickyBroadcast) return
        if (!PizzeriaCompartida.pizzeria.haySesion()) return

        val conectividad = context.getSystemService(ConnectivityManager::class.java)
        val red = conectividad.getNetworkCapabilities(conectividad.activeNetwork)
        if (red?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) {
            Toast.makeText(context, "Conectado a Wi-Fi: sincronizando pedidos", Toast.LENGTH_LONG).show()
            alConectarWifi()
        } else {
            Toast.makeText(context, "Sin Wi-Fi: los pedidos se sincronizan cuando vuelva", Toast.LENGTH_LONG).show()
        }
    }
}
