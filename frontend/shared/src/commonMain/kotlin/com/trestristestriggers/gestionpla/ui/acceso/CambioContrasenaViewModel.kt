package com.trestristestriggers.gestionpla.ui.acceso

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trestristestriggers.gestionpla.red.FalloApi
import com.trestristestriggers.gestionpla.sesion.Sesion
import kotlinx.coroutines.launch

class CambioContrasenaViewModel(private val sesion: Sesion) : ViewModel() {
    var actual by mutableStateOf("")
    var nueva by mutableStateOf("")
    var repetida by mutableStateOf("")
    var error by mutableStateOf<String?>(null)
        private set
    var enviando by mutableStateOf(false)
        private set

    fun cambiar() {
        if (enviando) return
        error = when {
            actual.isEmpty() || nueva.isEmpty() -> "Rellena los tres campos"
            nueva != repetida -> "Las dos contraseñas nuevas no coinciden"
            else -> null
        }
        if (error != null) return
        enviando = true
        viewModelScope.launch {
            try {
                sesion.cambiarContrasena(actual, nueva)
                vaciar()
            } catch (e: FalloApi) {
                error = e.message
            } finally {
                enviando = false
            }
        }
    }

    fun salir() {
        vaciar()
        error = null
        viewModelScope.launch { sesion.salir() }
    }

    private fun vaciar() {
        actual = ""
        nueva = ""
        repetida = ""
    }
}