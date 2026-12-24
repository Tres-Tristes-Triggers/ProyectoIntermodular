package com.trestristestriggers.gestionpla

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trestristestriggers.gestionpla.sesion.EstadoSesion
import com.trestristestriggers.gestionpla.sesion.Sesion
import com.trestristestriggers.gestionpla.ui.acceso.ErrorAcceso
import com.trestristestriggers.gestionpla.ui.acceso.MarcoAcceso
import com.trestristestriggers.gestionpla.ui.acceso.PantallaAcceso
import com.trestristestriggers.gestionpla.ui.acceso.PantallaCambioContrasena
import com.trestristestriggers.gestionpla.ui.componentes.Boton
import com.trestristestriggers.gestionpla.ui.navegacion.PantallaBase
import com.trestristestriggers.gestionpla.ui.tema.PlTema
import com.trestristestriggers.gestionpla.ui.tema.TemaGestionPla
import kotlinx.coroutines.launch

@Composable
fun App(sesion: Sesion) {
    val estado by sesion.estado.collectAsStateWithLifecycle()
    val alcance = rememberCoroutineScope()

    LaunchedEffect(sesion) {
        // Al girar el móvil App empieza de nuevo, pero la sesión ya está comprobada
        if (sesion.estado.value is EstadoSesion.Comprobando) sesion.recuperar()
    }

    TemaGestionPla {
        when (val e = estado) {
            EstadoSesion.Comprobando -> MarcoAcceso {
                CircularProgressIndicator(color = PlTema.colores.accentGold)
            }
            is EstadoSesion.SinComprobar -> MarcoAcceso {
                ErrorAcceso(e.mensaje)
                Boton("Reintentar", { alcance.launch { sesion.recuperar() } }, Modifier.fillMaxWidth())
            }
            is EstadoSesion.Fuera -> PantallaAcceso(sesion, e.aviso)
            is EstadoSesion.CambiarContrasena -> PantallaCambioContrasena(sesion)
            is EstadoSesion.Dentro -> PantallaBase(
                cliente = sesion.api,
                usuario = e.usuario,
                dispositivo = sesion.dispositivo,
                onCerrarSesion = { alcance.launch { sesion.salir() } },
            )
        }
    }
}
