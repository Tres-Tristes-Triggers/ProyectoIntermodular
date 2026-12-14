package com.trestristestriggers.gestionpla.ui.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaClaro = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = Blanco,
    primaryContainer = AzulNavegacion,
    onPrimaryContainer = Blanco,
    secondary = DoradoAcento,
    onSecondary = AzulNavegacion,
    background = FondoContenido,
    onBackground = TextoSobreSuperficie,
    surface = Superficie,
    onSurface = TextoSobreSuperficie
)

@Composable
fun TemaGestionPla(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaClaro,
        content = contenido
    )
}
