package com.example.pizzeria.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.pizzeria.datos.Actividad
import com.example.pizzeria.utilidades.intentar

class ActividadesViewModel : BaseViewModel() {

    val actividades: LiveData<List<Actividad>> = pizzeria.actividadesEnVivo.asLiveData()

    fun agregarNota(texto: String, pedidoId: Int?): String? = intentar { pizzeria.agregarNota(texto, pedidoId) }

    fun editarNota(id: Int, texto: String): String? = intentar { pizzeria.editarNota(id, texto) }
}
