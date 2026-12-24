package com.trestristestriggers.gestionpla.ui.inicio

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trestristestriggers.gestionpla.red.FalloApi
import kotlinx.coroutines.launch

class InicioViewModel(private val api: InicioApi) : ViewModel() {

    var inicio by mutableStateOf<RespuestaInicio?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        if (cargando) return

        cargando = true
        error = null

        viewModelScope.launch {
            try {
                inicio = api.obtenerInicio()
            } catch (e: FalloApi) {
                error = e.message
            } finally {
                cargando = false
            }
        }
    }
}