package com.trestristestriggers.gestionpla

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.sesion.Dispositivo
import com.trestristestriggers.gestionpla.sesion.Sesion

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val sesion = Sesion(ClienteApi("http://localhost:8080"), Dispositivo.ESCRITORIO)
    ComposeViewport {
        App(sesion)
    }
}