package com.example.pizzeria

import android.app.Application
import com.example.pizzeria.servicios.Avisos
import com.example.pizzeria.datos.PizzeriaCompartida
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// escucha los avisos de la pizzeria mientras la app este viva, aunque no haya ninguna pantalla abierta
class PizzeriaApp : Application() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        Avisos.crearCanales(this)
        val pizzeria = PizzeriaCompartida.pizzeria

        scope.launch {
            pizzeria.avisos.collect { Avisos.mostrar(this@PizzeriaApp, it) }
        }

        // cada 10 s revisa si hay pedidos que llevan mucho en preparacion
        scope.launch {
            while (true) {
                delay(10_000)
                pizzeria.revisarPendientes()
            }
        }
    }
}
