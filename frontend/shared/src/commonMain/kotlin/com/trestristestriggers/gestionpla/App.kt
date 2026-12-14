package com.trestristestriggers.gestionpla

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.trestristestriggers.gestionpla.ui.navegacion.PantallaBase
import com.trestristestriggers.gestionpla.ui.tema.TemaGestionPla

@Composable
@Preview
fun App() {
    TemaGestionPla {
        PantallaBase()
    }
}
