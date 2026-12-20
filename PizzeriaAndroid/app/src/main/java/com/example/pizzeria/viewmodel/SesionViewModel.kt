package com.example.pizzeria.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.pizzeria.datos.Usuario
import com.example.pizzeria.utilidades.DatoInvalidoException
import kotlinx.coroutines.launch

data class EstadoSesion(
    val validando: Boolean = false,
    val errorLogin: String? = null,
    val avisoLogin: String? = null,
    val recuperando: Boolean = false,
    val usuarioRecuperacion: String? = null,
    val correoRecuperacion: String? = null,
    val errorRecuperacion: String? = null
)

// login, cierre de sesion y recuperacion de clave
class SesionViewModel : BaseViewModel() {

    val usuario: LiveData<Usuario?> = pizzeria.usuarioEnVivo.asLiveData()

    private val _estado = MutableLiveData(EstadoSesion())
    val estado: LiveData<EstadoSesion> = _estado

    init {
        // si la sesion se cerro sola se avisa en el login
        viewModelScope.launch {
            pizzeria.usuarioEnVivo.collect { usuario ->
                val motivo = pizzeria.motivoCierre
                if (usuario == null && motivo != null) _estado.value = actual().copy(errorLogin = motivo)
            }
        }
    }

    private fun actual() = _estado.value ?: EstadoSesion()

    fun ingresar(nombre: String, clave: String, alEntrar: (Usuario) -> Unit) {
        if (actual().validando) return
        viewModelScope.launch {
            _estado.value = actual().copy(validando = true, errorLogin = null, avisoLogin = null)
            try {
                val ingresado = pizzeria.iniciarSesion(nombre, clave)
                _estado.value = actual().copy(validando = false)
                alEntrar(ingresado)
            } catch (e: DatoInvalidoException) {
                _estado.value = actual().copy(validando = false, errorLogin = e.message)
            }
        }
    }

    fun limpiarErrorLogin() {
        if (actual().errorLogin != null || actual().avisoLogin != null) _estado.value = actual().copy(errorLogin = null, avisoLogin = null)
    }

    fun cerrarSesion() {
        pizzeria.cerrarSesion()
        _estado.value = EstadoSesion()
    }

    fun pedirCodigo(usuarioOCorreo: String) {
        if (actual().recuperando) return
        viewModelScope.launch {
            _estado.value = actual().copy(recuperando = true, errorRecuperacion = null)
            try {
                val (usuario, correo) = pizzeria.solicitarRecuperacion(usuarioOCorreo)
                _estado.value = actual().copy(recuperando = false, usuarioRecuperacion = usuario, correoRecuperacion = correo)
            } catch (e: DatoInvalidoException) {
                _estado.value = actual().copy(recuperando = false, errorRecuperacion = e.message)
            }
        }
    }

    fun restablecerClave(codigo: String, nueva: String, confirmacion: String, alTerminar: () -> Unit) {
        val usuario = actual().usuarioRecuperacion ?: return
        if (actual().recuperando) return
        viewModelScope.launch {
            _estado.value = actual().copy(recuperando = true, errorRecuperacion = null)
            try {
                pizzeria.restablecerClave(usuario, codigo, nueva, confirmacion)
                _estado.value = EstadoSesion(avisoLogin = "Clave actualizada, ingresa con tu nueva clave")
                alTerminar()
            } catch (e: DatoInvalidoException) {
                _estado.value = actual().copy(recuperando = false, errorRecuperacion = e.message)
            }
        }
    }

    fun cancelarRecuperacion() {
        _estado.value = actual().copy(usuarioRecuperacion = null, correoRecuperacion = null, errorRecuperacion = null)
    }
}
