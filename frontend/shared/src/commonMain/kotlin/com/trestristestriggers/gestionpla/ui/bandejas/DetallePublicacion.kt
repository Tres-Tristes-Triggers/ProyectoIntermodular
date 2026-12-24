package com.trestristestriggers.gestionpla.ui.bandejas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.bandejas.PublicacionDetalle
import com.trestristestriggers.gestionpla.ui.componentes.Boton
import com.trestristestriggers.gestionpla.ui.componentes.Insignia
import com.trestristestriggers.gestionpla.ui.componentes.TamanoBoton
import com.trestristestriggers.gestionpla.ui.componentes.TipoBoton
import com.trestristestriggers.gestionpla.ui.tema.PlTema

@Composable
fun DetallePublicacion(
    publicacion: PublicacionDetalle,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    val forma = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Boton(
            texto = "Volver",
            onClick = onVolver,
            tipo = TipoBoton.Secundario,
            tamano = TamanoBoton.Pequeno,
        )
        Column(
            modifier = Modifier
                .widthIn(max = 800.dp)
                .fillMaxWidth()
                .background(c.surface, forma)
                .border(2.dp, c.accentGold, forma)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            publicacion.etiqueta?.let { Insignia(it.nombre) }
            Text(publicacion.titulo, style = t.tituloSeccion, color = c.textPrimary)
            Text(
                textoAutor(publicacion.autor, publicacion.publicadaEn),
                style = t.cuerpoPequeno,
                color = c.textSecondary,
            )
            Text(
                "Para: " + publicacion.grupos.joinToString { it.nombre }.ifEmpty { "Todos" },
                style = t.cuerpoPequeno,
                color = c.textSecondary,
            )
            SelectionContainer {
                Text(publicacion.texto, style = t.cuerpo, color = c.textPrimary)
            }
        }
    }
}