package com.trestristestriggers.gestionpla.ui.acceso

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.componentes.Escudo
import com.trestristestriggers.gestionpla.ui.componentes.PlIcono
import com.trestristestriggers.gestionpla.ui.tema.PlTema

@Composable
internal fun MarcoAcceso(contenido: @Composable ColumnScope.() -> Unit) {
    val c = PlTema.colores
    BoxWithConstraints(Modifier.fillMaxSize().background(c.brandNavy).safeDrawingPadding()) {
        val ancha = maxWidth >= 840.dp
        Box(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (ancha) {
                Row(
                    Modifier
                        .border(1.dp, c.accentGold, RoundedCornerShape(20.dp))
                        .padding(horizontal = 56.dp, vertical = 44.dp),
                    horizontalArrangement = Arrangement.spacedBy(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Escudo(tamano = 200.dp)
                    Formulario(contenido)
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(40.dp),
                ) {
                    Escudo(tamano = 220.dp)
                    Formulario(contenido)
                }
            }
        }
    }
}

@Composable
private fun Formulario(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.widthIn(max = 380.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = contenido
    )
}

@Composable
internal fun TextoAcceso(texto: String) {
    Text(
        texto,
        style = PlTema.tipografia.cuerpo,
        color = PlTema.colores.textOnBrand,
        textAlign = TextAlign.Center
    )
}

@Composable
internal fun ErrorAcceso(mensaje: String) {
    val c = PlTema.colores
    Text(
        text = mensaje,
        style = PlTema.tipografia.cuerpo,
        color = c.error,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(c.errorSurface, RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

