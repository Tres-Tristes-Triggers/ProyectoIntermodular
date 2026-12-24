package com.trestristestriggers.gestionpla.ui.perfil

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trestristestriggers.gestionpla.red.FalloApi
import kotlinx.coroutines.launch

class PerfilViewModel(private val api: PerfilApi) : ViewModel() {

    var ficha by mutableStateOf<FichaPerfil?>(null)
        private set

    var foto by mutableStateOf<ByteArray?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var guardandoFoto by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun cargar(usuarioId: Long) {
        if (cargando) return

        cargando = true
        error = null
        foto = null

        viewModelScope.launch {
            try {
                val recibida = api.obtenerFicha(usuarioId)
                ficha = recibida
                if (recibida.tieneFoto) {
                    foto = api.obtenerFoto(usuarioId)
                }
            } catch (e: FalloApi) {
                error = e.message
            } finally {
                cargando = false
            }
        }
    }

    fun cambiarFoto(imagen: ByteArray) {
        val usuarioId = ficha?.id ?: return
        if (guardandoFoto) return

        guardandoFoto = true
        error = null

        viewModelScope.launch {
            try {
                api.cambiarFoto(imagen)
                ficha = api.obtenerFicha(usuarioId)
                foto = api.obtenerFoto(usuarioId)
            } catch (e: FalloApi) {
                error = e.message
            } finally {
                guardandoFoto = false
            }
        }
    }
}