package com.trestristestriggers.gestionpla.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trestristestriggers.gestionpla.ui.tema.PlTema
import com.trestristestriggers.gestionpla.ui.tema.VistaPrevia

@Composable
fun WebElementoNav(
    elemento: ElementoNavegacion,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = PlTema.colores
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .then(
                if (activo) Modifier.background(c.primary).bordes(c.accentGold, abajo = 3.dp)
                else Modifier
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icono(elemento.icono, contentDescription = null, tamano = 18.dp, tinte = c.iconOnBrand)
        Text(
            text = elemento.etiqueta,
            style = PlTema.tipografia.etiqueta.copy(
                fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = c.textOnBrand,
            maxLines = 1,
        )
    }
}

@Composable
fun WebCabecera(
    seleccionado: String,
    onSeleccionar: (ElementoNavegacion) -> Unit,
    nombreUsuario: String,
    rolUsuario: String,
    modifier: Modifier = Modifier,
    elementos: List<ElementoNavegacion> = Navegacion.web,
    onUsuarioClick: () -> Unit = {},
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(c.brandNavy)
            .bordes(c.accentGold, abajo = 4.dp)
            .padding(horizontal = 60.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Escudo(tamano = 44.dp)
            Column {
                Text("Policía Local", style = t.boton.copy(fontWeight = FontWeight.Bold), color = c.textOnBrand)
                Text(
                    "ALMASSORA",
                    style = t.mini.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp),
                    color = c.accentGold,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            elementos.forEach { e ->
                WebElementoNav(e, activo = e.clave == seleccionado, onClick = { onSeleccionar(e) })
            }
        }
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable(role = Role.Button, onClick = onUsuarioClick),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(tamano = 38.dp)
            Column {
                Text(nombreUsuario, style = t.etiqueta, color = c.textOnBrand, maxLines = 1)
                Text(rolUsuario, style = t.mini, color = c.accentGold, maxLines = 1)
            }
            Icono(PlIcono.ChevronAbajo, contentDescription = null, tamano = 16.dp, tinte = c.iconOnBrand)
        }
    }
}

@Composable
fun WebEncabezadoPagina(
    titulo: String,
    modifier: Modifier = Modifier,
    ruta: String? = null,
) {
    val c = PlTema.colores
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(c.surface)
            .bordes(c.border, abajo = 1.dp)
            .padding(horizontal = 60.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (ruta != null) Text(ruta, style = PlTema.tipografia.detalle, color = c.primary)
        Text(titulo, style = PlTema.tipografia.tituloPagina, color = c.textPrimary)
    }
}

@Composable
fun WebPie(
    modifier: Modifier = Modifier,
    textoIzquierda: String = "© 2026 Policía Local de Almassora",
    textoDerecha: String = "Portal interno del agente · Uso restringido",
) {
    val c = PlTema.colores
    val estilo = PlTema.tipografia.cuerpoPequeno
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(c.brandNavy)
            .bordes(c.accentGold, arriba = 4.dp)
            .padding(horizontal = 60.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(textoIzquierda, style = estilo, color = c.textOnBrand)
        Text(textoDerecha, style = estilo, color = c.textOnBrand)
    }
}

@Composable
private fun MuestrasWebElementoNav() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WebElementoNav(Navegacion.inicio, activo = true, onClick = {})
        WebElementoNav(Navegacion.calendario, activo = false, onClick = {})
    }
}

@Preview(name = "Día", group = "Web · Elemento nav")
@Composable
private fun WebElementoNavDiaPreview() = VistaPrevia { MuestrasWebElementoNav() }

@Preview(name = "Noche", group = "Web · Elemento nav")
@Composable
private fun WebElementoNavNochePreview() = VistaPrevia(modoNoche = true) { MuestrasWebElementoNav() }

@Composable
private fun MuestraWebCabecera() {
    var seleccionado by remember { mutableStateOf(Navegacion.inicio.clave) }
    WebCabecera(
        seleccionado = seleccionado,
        onSeleccionar = { seleccionado = it.clave },
        nombreUsuario = "Laura Martínez",
        rolUsuario = "Agente",
    )
}

@Preview(name = "Día", group = "Web · Cabecera", widthDp = 1440)
@Composable
private fun WebCabeceraDiaPreview() = VistaPrevia(relleno = 0.dp) { MuestraWebCabecera() }

@Preview(name = "Noche", group = "Web · Cabecera", widthDp = 1440)
@Composable
private fun WebCabeceraNochePreview() = VistaPrevia(modoNoche = true, relleno = 0.dp) { MuestraWebCabecera() }

@Composable
private fun MuestrasWebEncabezadoPagina() {
    WebEncabezadoPagina("Inicio")
    WebEncabezadoPagina("Solicitudes", ruta = "Inicio / Solicitudes")
}

@Preview(name = "Día", group = "Web · Encabezado página", widthDp = 1000)
@Composable
private fun WebEncabezadoPaginaDiaPreview() = VistaPrevia(relleno = 0.dp) { MuestrasWebEncabezadoPagina() }

@Preview(name = "Noche", group = "Web · Encabezado página", widthDp = 1000)
@Composable
private fun WebEncabezadoPaginaNochePreview() = VistaPrevia(modoNoche = true, relleno = 0.dp) { MuestrasWebEncabezadoPagina() }

@Preview(name = "Día", group = "Web · Pie", widthDp = 1000)
@Composable
private fun WebPieDiaPreview() = VistaPrevia(relleno = 0.dp) { WebPie() }

@Preview(name = "Noche", group = "Web · Pie", widthDp = 1000)
@Composable
private fun WebPieNochePreview() = VistaPrevia(modoNoche = true, relleno = 0.dp) { WebPie() }
