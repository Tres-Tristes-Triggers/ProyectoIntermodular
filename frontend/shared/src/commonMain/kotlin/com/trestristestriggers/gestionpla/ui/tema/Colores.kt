package com.trestristestriggers.gestionpla.ui.tema

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Immutable
data class Colores(
    val brandNavy: Color,
    val brandNavyHover: Color,
    val backgroundContent: Color,
    val backgroundSubtle: Color,
    val surface: Color,
    val surfaceHover: Color,
    val nav: Color,
    val primary: Color,
    val primaryHover: Color,
    val accentGold: Color,
    val accentGoldDark: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color,
    val textOnBrand: Color,
    val iconDefault: Color,
    val iconActive: Color,
    val iconOnBrand: Color,
    val border: Color,
    val borderStrong: Color,
    val focus: Color,
    val error: Color,
    val errorSurface: Color,
    val success: Color,
    val successSurface: Color,
    val warning: Color,
    val warningSurface: Color,
    val turnoManana: Color,
    val turnoTarde: Color,
    val turnoNoche: Color,
)

// Colores del prototipo de Figma (variables de la pantalla principal y de grupos)
val AzulNavegacion = Color(0xFF0B1F3A)    // color-nav: barras superior e inferior
val AzulPrimario = Color(0xFF1F4E79)      // color-primary: botón seleccionado, botones de acción
val DoradoAcento = Color(0xFFD9A823)      // color-accent-gold: líneas de las barras y bordes de tarjetas
val FondoContenido = Color(0xFFF4F6F8)    // color-background-content: fondo de las pantallas
val Superficie = Color(0xFFFFFFFF)        // color-surface: tarjetas
val TextoSobreSuperficie = Color(0xFF1D1B20)
val Blanco = Color(0xFFFFFFFF)

// Colores de los turnos
val TurnoManana = Color(0xFFCFC31B)
val TurnoTarde = Color(0xFF5A7836)
val TurnoNoche = Color(0xFFBE6E57)
val TurnoLibre = AzulPrimario

val ColoresDia = Colores(
    brandNavy = Color(0xFF0B1F3A),
    brandNavyHover = Color(0xFF06172E),
    backgroundContent = Color(0xFFF4F6F8),
    backgroundSubtle = Color(0xFFEEF2F5),
    surface = Color(0xFFFFFFFF),
    surfaceHover = Color(0xFFE7EDF2),
    nav = Color(0xFF0B1F3A),
    primary = Color(0xFF1F4E79),
    primaryHover = Color(0xFF163B5C),
    accentGold = Color(0xFFD9A823),
    accentGoldDark = Color(0xFFA87510),
    textPrimary = Color(0xFF16202A),
    textSecondary = Color(0xFF5F6B76),
    textDisabled = Color(0xFF98A2AD),
    textOnBrand = Color(0xFFFFFFFF),
    iconDefault = Color(0xFF5F6B76),
    iconActive = Color(0xFF1F4E79),
    iconOnBrand = Color(0xFFFFFFFF),
    border = Color(0xFFD7DEE5),
    borderStrong = Color(0xFFAEB8C2),
    focus = Color(0xFFD9A823),
    error = Color(0xFFB3261E),
    errorSurface = Color(0xFFFDECEA),
    success = Color(0xFF287A49),
    successSurface = Color(0xFFE9F7EE),
    warning = Color(0xFFA86800),
    warningSurface = Color(0xFFFFF4D6),
    turnoManana = Color(0xFFCFC31B),
    turnoTarde = Color(0xFF5A7836),
    turnoNoche = Color(0xFFBE6E57),
)

val ColoresNoche = Colores(
    brandNavy = Color(0xFF0B1F3A),
    brandNavyHover = Color(0xFF06172E),
    backgroundContent = Color(0xFF101C2D),
    backgroundSubtle = Color(0xFF14243A),
    surface = Color(0xFF17283E),
    surfaceHover = Color(0xFF20354C),
    nav = Color(0xFF0B1F3A),
    primary = Color(0xFF4B8FD1),
    primaryHover = Color(0xFF326FAE),
    accentGold = Color(0xFFF0C552),
    accentGoldDark = Color(0xFFD9A823),
    textPrimary = Color(0xFFF3F6FA),
    textSecondary = Color(0xFFAAB7C5),
    textDisabled = Color(0xFF718096),
    textOnBrand = Color(0xFFFFFFFF),
    iconDefault = Color(0xFFAAB7C5),
    iconActive = Color(0xFFF0C552),
    iconOnBrand = Color(0xFFFFFFFF),
    border = Color(0xFF2E4259),
    borderStrong = Color(0xFF49627C),
    focus = Color(0xFFF0C552),
    error = Color(0xFFFFB4AB),
    errorSurface = Color(0xFF5D1F23),
    success = Color(0xFF67D494),
    successSurface = Color(0xFF173D2A),
    warning = Color(0xFFFFCB6B),
    warningSurface = Color(0xFF4A3515),
    turnoManana = Color(0xFFCFC31B),
    turnoTarde = Color(0xFF5A7836),
    turnoNoche = Color(0xFFBE6E57),
)

private fun Colores.muestras(): List<Pair<String, Color>> = listOf(
    "brandNavy" to brandNavy,
    "brandNavyHover" to brandNavyHover,
    "backgroundContent" to backgroundContent,
    "backgroundSubtle" to backgroundSubtle,
    "surface" to surface,
    "surfaceHover" to surfaceHover,
    "nav" to nav,
    "primary" to primary,
    "primaryHover" to primaryHover,
    "accentGold" to accentGold,
    "accentGoldDark" to accentGoldDark,
    "textPrimary" to textPrimary,
    "textSecondary" to textSecondary,
    "textDisabled" to textDisabled,
    "textOnBrand" to textOnBrand,
    "iconDefault" to iconDefault,
    "iconActive" to iconActive,
    "iconOnBrand" to iconOnBrand,
    "border" to border,
    "borderStrong" to borderStrong,
    "focus" to focus,
    "error" to error,
    "errorSurface" to errorSurface,
    "success" to success,
    "successSurface" to successSurface,
    "warning" to warning,
    "warningSurface" to warningSurface,
    "turnoManana" to turnoManana,
    "turnoTarde" to turnoTarde,
    "turnoNoche" to turnoNoche,
)

private fun Color.hex(): String =
    "#" + (toArgb() and 0xFFFFFF).toString(16).padStart(6, '0').uppercase()

@Composable
private fun MuestraColor(nombre: String, color: Color, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(36.dp)
                .background(color, RoundedCornerShape(8.dp))
                .border(1.dp, PlTema.colores.border, RoundedCornerShape(8.dp)),
        )
        Column(Modifier.padding(start = 10.dp)) {
            Text(nombre, style = PlTema.tipografia.etiqueta, color = PlTema.colores.textPrimary)
            Text(color.hex(), style = PlTema.tipografia.detalle, color = PlTema.colores.textSecondary)
        }
    }
}

@Composable
private fun PaletaColores() {
    PlTema.colores.muestras().chunked(2).forEach { fila ->
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            fila.forEach { (nombre, color) -> MuestraColor(nombre, color, Modifier.weight(1f)) }
            if (fila.size == 1) Box(Modifier.weight(1f))
        }
    }
}

@Preview(name = "Día", group = "Tema · Colores", widthDp = 520)
@Composable
private fun ColoresDiaPreview() = VistaPrevia { PaletaColores() }

@Preview(name = "Noche", group = "Tema · Colores", widthDp = 520)
@Composable
private fun ColoresNochePreview() = VistaPrevia(modoNoche = true) { PaletaColores() }
