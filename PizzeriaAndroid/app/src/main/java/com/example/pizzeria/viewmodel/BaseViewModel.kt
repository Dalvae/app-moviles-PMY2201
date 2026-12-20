package com.example.pizzeria.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeria.datos.PizzeriaCompartida
import com.example.pizzeria.datos.TipoActividad
import com.example.pizzeria.utilidades.DatoInvalidoException
import com.example.pizzeria.utilidades.SesionExpiradaException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// lo que comparten los viewmodels: el repositorio, el mensaje de carga, el snackbar y el manejo de errores
abstract class BaseViewModel : ViewModel() {

    protected val pizzeria = PizzeriaCompartida.pizzeria

    private val _guardando = MutableLiveData<String?>(null)
    val guardando: LiveData<String?> = _guardando

    private val _mensaje = MutableLiveData<String?>(null)
    val mensaje: LiveData<String?> = _mensaje

    protected fun ocupado(): Boolean = _guardando.value != null

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    // corre una accion contra el servidor con su mensaje de carga; si falla muestra el error sin cerrar la app
    protected fun ejecutar(cargando: String, exito: String?, alTerminar: () -> Unit = {}, accion: suspend () -> Unit) {
        if (ocupado()) return
        viewModelScope.launch {
            _guardando.value = cargando
            val error = intentarEnServidor(accion)
            _guardando.value = null
            if (!pizzeria.haySesion()) return@launch
            if (error != null) {
                _mensaje.value = error
                return@launch
            }
            if (exito != null) _mensaje.value = exito
            alTerminar()
        }
    }

    protected suspend fun intentarEnServidor(bloque: suspend () -> Unit): String? {
        try {
            bloque()
            return null
        } catch (e: SesionExpiradaException) {
            pizzeria.cerrarSesion(e.message)
            return e.message
        } catch (e: DatoInvalidoException) {
            pizzeria.registrar(TipoActividad.ERROR, e.message ?: "Error")
            return e.message
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            pizzeria.registrar(TipoActividad.ERROR, "Error inesperado: ${e.message}")
            return "Ocurrio un error inesperado, intenta de nuevo"
        }
    }
}
