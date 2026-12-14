package com.trestristestriggers.gestionpla.ui.tema

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.roundToInt

enum class TamanoLetra(val etiqueta: String, val tamanoMuestra: TextUnit) {
    Pequeno("Pequeño", 13.sp),
    Normal("Normal", 17.sp),
    Grande("Grande", 22.sp);

    val escala: Float get() = tamanoMuestra.value / Normal.tamanoMuestra.value
}

@Immutable
data class Tipografia(
    val tituloPagina: TextStyle,
    val tituloModal: TextStyle,
    val tituloSeccion: TextStyle,
    val tituloBarra: TextStyle,
    val boton: TextStyle,
    val cuerpoDestacado: TextStyle,
    val cuerpo: TextStyle,
    val etiqueta: TextStyle,
    val cuerpoPequeno: TextStyle,
    val detalle: TextStyle,
    val mini: TextStyle,
)

private const val TAMANO_MINIMO_SP = 10f

fun tipografia(
    tamano: TamanoLetra = TamanoLetra.Normal,
    familia: FontFamily = FontFamily.Default,
): Tipografia {
    fun estilo(base: Float, peso: FontWeight) = TextStyle(
        fontFamily = familia,
        fontWeight = peso,
        fontSize = max(TAMANO_MINIMO_SP, (base * tamano.escala).roundToInt().toFloat()).sp,
    )
    return Tipografia(
        tituloPagina = estilo(28f, FontWeight.Bold),
        tituloModal = estilo(24f, FontWeight.Medium),
        tituloSeccion = estilo(22f, FontWeight.Bold),
        tituloBarra = estilo(20f, FontWeight.SemiBold),
        boton = estilo(17f, FontWeight.SemiBold),
        cuerpoDestacado = estilo(16f, FontWeight.SemiBold),
        cuerpo = estilo(15f, FontWeight.Normal),
        etiqueta = estilo(14f, FontWeight.SemiBold),
        cuerpoPequeno = estilo(13f, FontWeight.Normal),
        detalle = estilo(12f, FontWeight.Normal),
        mini = estilo(11f, FontWeight.Normal),
    )
}

private fun Tipografia.estilos(): List<Pair<String, TextStyle>> = listOf(
    "tituloPagina" to tituloPagina,
    "tituloModal" to tituloModal,
    "tituloSeccion" to tituloSeccion,
    "tituloBarra" to tituloBarra,
    "boton" to boton,
    "cuerpoDestacado" to cuerpoDestacado,
    "cuerpo" to cuerpo,
    "etiqueta" to etiqueta,
    "cuerpoPequeno" to cuerpoPequeno,
    "detalle" to detalle,
    "mini" to mini,
)

@Composable
private fun EscalaTipografica() {
    Rotulo("Tamaño de letra: ${PlTema.tamanoLetra.etiqueta}")
    PlTema.tipografia.estilos().forEach { (nombre, estilo) ->
        Column {
            Text("Policía Local Almassora", style = estilo, color = PlTema.colores.textPrimary)
            Rotulo("$nombre · ${estilo.fontSize.value.toInt()} sp")
        }
    }
}

@Preview(name = "Pequeño", group = "Tema · Tipografía", widthDp = 420)
@Composable
private fun TipografiaPequenoPreview() = VistaPrevia(tamanoLetra = TamanoLetra.Pequeno) { EscalaTipografica() }

@Preview(name = "Normal", group = "Tema · Tipografía", widthDp = 420)
@Composable
private fun TipografiaNormalPreview() = VistaPrevia { EscalaTipografica() }

@Preview(name = "Grande", group = "Tema · Tipografía", widthDp = 420)
@Composable
private fun TipografiaGrandePreview() = VistaPrevia(tamanoLetra = TamanoLetra.Grande) { EscalaTipografica() }
