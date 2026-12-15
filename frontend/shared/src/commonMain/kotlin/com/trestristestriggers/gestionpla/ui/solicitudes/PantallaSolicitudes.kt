package com.trestristestriggers.gestionpla.ui.solicitudes

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.componentes.ElementoLista
import com.trestristestriggers.gestionpla.ui.componentes.PlIcono
import com.trestristestriggers.gestionpla.ui.tema.TemaGestionPla

// Solo el contenido: las barras las pone PantallaBase
@Composable
fun PantallaSolicitudes(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ElementoLista(
            titulo = "Vacaciones de verano",
            subtitulo = null,
            onClick = {},
            modifier = Modifier.padding(bottom = 16.dp),
            icono = PlIcono.Playa,
            insignia = null
        )
        ElementoLista(
            titulo = "Permisos",
            subtitulo = null,
            onClick = {},
            modifier = Modifier.padding(bottom = 16.dp),
            icono = PlIcono.Formulario,
            insignia = null
        )
        ElementoLista(
            titulo = "Cambios de turno",
            subtitulo = null,
            onClick = {},
            modifier = Modifier.padding(bottom = 16.dp),
            icono = PlIcono.Intercambio,
            insignia = null
        )
        ElementoLista(
            titulo = "Pendientes de resolución",
            subtitulo = null,
            onClick = {},
            modifier = Modifier.padding(bottom = 16.dp),
            icono = PlIcono.Check,
            insignia = null
        )
    }
}

@Preview
@Composable
fun PantallaNovedadesPreview() {
    TemaGestionPla {
        PantallaSolicitudes()
    }
}
