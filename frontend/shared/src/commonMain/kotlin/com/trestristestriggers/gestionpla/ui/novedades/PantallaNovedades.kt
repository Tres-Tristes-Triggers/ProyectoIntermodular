package com.trestristestriggers.gestionpla.ui.novedades

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.trestristestriggers.gestionpla.ui.tema.TemaGestionPla

// Solo el contenido: las barras las pone PantallaBase
@Composable
fun PantallaNovedades(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Pantalla de novedades (pendiente)")
    }
}

@Preview
@Composable
fun PantallaNovedadesPreview() {
    TemaGestionPla {
        PantallaNovedades()
    }
}
