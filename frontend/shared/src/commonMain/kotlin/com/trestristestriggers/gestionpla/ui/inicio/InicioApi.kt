package com.trestristestriggers.gestionpla.ui.inicio

import com.trestristestriggers.gestionpla.red.ClienteApi

class InicioApi(private val cliente: ClienteApi) {

    suspend fun obtenerInicio(): RespuestaInicio {
        return cliente.get("/api/inicio")
    }
}