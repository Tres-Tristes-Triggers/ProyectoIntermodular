package com.trestristestriggers.gestionpla.ui.acceso

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trestristestriggers.gestionpla.red.ErrorApi
import com.trestristestriggers.gestionpla.red.FalloApi
import com.trestristestriggers.gestionpla.sesion.Sesion
import kotlinx.coroutines.launch

class AccesoViewModel (private val sesion: Sesion) : ViewModel() {
    var nip by mutableStateOf("")
    var contrasena by mutableStateOf("")
    var error by mutableStateOf<String?>(null)
        private set
    var enviando by mutableStateOf(false)
        private set

    fun entrar() {
        if (enviando) return
        if (nip.isBlank() || contrasena.isEmpty()) {
            error = "Escribe tu NIP y tu contraseña"
            return
        }
        enviando = true
        error = null
        viewModelScope.launch {
            try {
                sesion.entrar(nip.trim(), contrasena)
                nip = ""
            } catch (e: FalloApi) {
                error = if (e is ErrorApi && e.codigo == "CREDENCIALES_INVALIDAS") {
                    "NIP o contraseña incorrectos"
                } else {
                    e.message
                }
            } finally {
                contrasena = ""
                enviando = false
            }
        }
    }
}