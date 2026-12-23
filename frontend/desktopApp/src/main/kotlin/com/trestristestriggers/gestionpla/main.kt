package com.trestristestriggers.gestionpla

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.sesion.Dispositivo
import com.trestristestriggers.gestionpla.sesion.Sesion
import kotlinx.coroutines.runBlocking

private const val SERVIDOR = "http://localhost:8080"

fun main() {
    val sesion = Sesion(ClienteApi(SERVIDOR), Dispositivo.ESCRITORIO)
    application {
        Window(
            onCloseRequest = {
                // Los equipos se comparten: al cerrar la ventana se cierra también la sesión
                runBlocking { sesion.salir() }
                exitApplication()
            },
            title = "GestionPLA",
        ) {
            App(sesion)
        }
    }
}