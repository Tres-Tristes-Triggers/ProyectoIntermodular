package com.trestristestriggers.gestionpla.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.tema.PlTema
import com.trestristestriggers.gestionpla.ui.tema.Rotulo
import com.trestristestriggers.gestionpla.ui.tema.VistaPrevia

enum class TipoBarraSuperior {
    Principal,

    Secundaria,
}

@Composable
fun MovilBarraSuperior(
    titulo: String,
    onAccion: () -> Unit,
    modifier: Modifier = Modifier,
    tipo: TipoBarraSuperior = TipoBarraSuperior.Principal,
) {
    val c = PlTema.colores
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .background(c.nav)
            .bordes(c.accentGold, abajo = 4.dp)
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onAccion),
            contentAlignment = Alignment.Center,
        ) {
            when (tipo) {
                TipoBarraSuperior.Principal ->
                    Icono(PlIcono.Menu, contentDescription = "Abrir menú", tamano = 28.dp, tinte = c.iconOnBrand)
                TipoBarraSuperior.Secundaria ->
                    Icono(PlIcono.ChevronIzquierda, contentDescription = "Volver", tamano = 28.dp, tinte = c.iconOnBrand)
            }
        }
        Text(
            text = titulo,
            style = PlTema.tipografia.tituloBarra,
            color = c.textOnBrand,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Escudo(tamano = 40.dp)
        }
    }
}

@Composable
fun MovilElementoNavInferior(
    elemento: ElementoNavegacion,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = PlTema.colores
    Column(
        modifier = modifier
            .height(68.dp)
            .then(if (activo) Modifier.background(c.primary) else Modifier)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icono(elemento.icono, contentDescription = null, tamano = 26.dp, tinte = c.iconOnBrand)
        Text(
            text = elemento.etiqueta,
            style = PlTema.tipografia.detalle.copy(
                fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = c.textOnBrand,
            maxLines = 1,
        )
    }
}

@Composable
fun MovilBarraNavegacionInferior(
    seleccionado: String,
    onSeleccionar: (ElementoNavegacion) -> Unit,
    modifier: Modifier = Modifier,
    elementos: List<ElementoNavegacion> = Navegacion.movilInferior,
) {
    val c = PlTema.colores
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(c.nav)
            .bordes(c.accentGold, arriba = 4.dp),
    ) {
        elementos.forEach { e ->
            MovilElementoNavInferior(
                elemento = e,
                activo = e.clave == seleccionado,
                onClick = { onSeleccionar(e) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun MovilElementoMenu(
    elemento: ElementoNavegacion,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilaMenuMovil(
        icono = elemento.icono,
        etiqueta = elemento.etiqueta,
        activo = activo,
        onClick = onClick,
        modifier = modifier.bordes(PlTema.colores.accentGold, abajo = 2.dp),
    )
}

@Composable
private fun FilaMenuMovil(
    icono: PlIcono,
    etiqueta: String,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val c = PlTema.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .then(if (activo) Modifier.background(c.primary) else Modifier)
            .then(modifier)
            .then(if (activo) Modifier.bordes(c.accentGold, inicio = 5.dp) else Modifier)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(start = if (activo) 15.dp else 20.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icono(icono, contentDescription = null, tamano = 26.dp, tinte = c.iconOnBrand)
        Text(
            text = etiqueta,
            style = PlTema.tipografia.cuerpoDestacado.copy(
                fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = c.textOnBrand,
            maxLines = 1,
        )
    }
}

@Composable
fun MovilMenuLateral(
    nombre: String,
    rol: String,
    seleccionado: String,
    onSeleccionar: (ElementoNavegacion) -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    elementos: List<ElementoNavegacion> = Navegacion.movilMenu,
    ancho: Dp = 300.dp,
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    Column(
        modifier = modifier
            .width(ancho)
            .fillMaxHeight()
            .background(c.nav)
            .bordes(c.accentGold, fin = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .bordes(c.accentGold, abajo = 4.dp)
                .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Escudo(tamano = 46.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(nombre, style = t.cuerpoDestacado.copy(fontWeight = FontWeight.Bold), color = c.textOnBrand, maxLines = 1)
                Text(rol, style = t.detalle, color = c.accentGold, maxLines = 1)
            }
        }
        elementos.forEach { e ->
            MovilElementoMenu(e, activo = e.clave == seleccionado, onClick = { onSeleccionar(e) })
        }
        Spacer(Modifier.weight(1f))
        FilaMenuMovil(
            icono = PlIcono.CerrarSesion,
            etiqueta = "Cerrar sesión",
            activo = false,
            onClick = onCerrarSesion,
            modifier = Modifier.bordes(SeparadorCerrarSesion, arriba = 2.dp),
        )
    }
}

@Composable
fun MovilTarjetaSeccion(
    titulo: String,
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    val c = PlTema.colores
    val forma = RoundedCornerShape(12.dp)
    Box(modifier = modifier.padding(top = 11.dp), propagateMinConstraints = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .sombra(forma, Color(0x1F0A1F3B), desenfoque = 6.dp, y = 2.dp)
                .clip(forma)
                .background(c.surface)
                .border(2.dp, c.accentGold, forma)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = contenido,
        )
        Text(
            text = titulo,
            style = PlTema.tipografia.cuerpoPequeno.copy(fontWeight = FontWeight.SemiBold),
            color = c.textPrimary,
            maxLines = 1,
            modifier = Modifier
                .wrapContentSize(Alignment.TopStart)
                .offset(x = 10.dp, y = (-11).dp)
                .background(c.backgroundContent)
                .padding(horizontal = 6.dp),
        )
    }
}

@Composable
fun MovilTarjetaSeccion(
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
) {
    MovilTarjetaSeccion(titulo = titulo, modifier = modifier) {
        Text(texto, style = PlTema.tipografia.cuerpo, color = PlTema.colores.textSecondary)
    }
}

@Composable
private fun MuestrasMovilBarraSuperior() {
    Rotulo("Principal")
    MovilBarraSuperior("Inicio", onAccion = {})
    Rotulo("Secundaria")
    MovilBarraSuperior("Detalle de solicitud", onAccion = {}, tipo = TipoBarraSuperior.Secundaria)
}

@Preview(name = "Día", group = "Móvil · Barra superior", widthDp = 390)
@Composable
private fun MovilBarraSuperiorDiaPreview() = VistaPrevia(relleno = 0.dp) { MuestrasMovilBarraSuperior() }

@Preview(name = "Noche", group = "Móvil · Barra superior", widthDp = 390)
@Composable
private fun MovilBarraSuperiorNochePreview() = VistaPrevia(modoNoche = true, relleno = 0.dp) { MuestrasMovilBarraSuperior() }

@Composable
private fun MuestrasMovilElementoNavInferior() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MovilElementoNavInferior(Navegacion.inicio, activo = true, onClick = {})
        MovilElementoNavInferior(Navegacion.calendario, activo = false, onClick = {})
    }
}

@Preview(name = "Día", group = "Móvil · Elemento nav inferior")
@Composable
private fun MovilElementoNavInferiorDiaPreview() = VistaPrevia { MuestrasMovilElementoNavInferior() }

@Preview(name = "Noche", group = "Móvil · Elemento nav inferior")
@Composable
private fun MovilElementoNavInferiorNochePreview() = VistaPrevia(modoNoche = true) { MuestrasMovilElementoNavInferior() }

@Composable
private fun MuestraMovilBarraNavegacionInferior() {
    var seleccionado by remember { mutableStateOf(Navegacion.inicio.clave) }
    MovilBarraNavegacionInferior(seleccionado, onSeleccionar = { seleccionado = it.clave })
}

@Preview(name = "Día", group = "Móvil · Barra navegación inferior", widthDp = 390)
@Composable
private fun MovilBarraNavegacionInferiorDiaPreview() = VistaPrevia(relleno = 0.dp) { MuestraMovilBarraNavegacionInferior() }

@Preview(name = "Noche", group = "Móvil · Barra navegación inferior", widthDp = 390)
@Composable
private fun MovilBarraNavegacionInferiorNochePreview() =
    VistaPrevia(modoNoche = true, relleno = 0.dp) { MuestraMovilBarraNavegacionInferior() }

@Composable
private fun MuestrasMovilElementoMenu() {
    Column {
        MovilElementoMenu(Navegacion.inicio, activo = true, onClick = {})
        MovilElementoMenu(Navegacion.solicitudes, activo = false, onClick = {})
    }
}

@Preview(name = "Día", group = "Móvil · Elemento menú", widthDp = 300)
@Composable
private fun MovilElementoMenuDiaPreview() = VistaPrevia(relleno = 0.dp) { MuestrasMovilElementoMenu() }

@Preview(name = "Noche", group = "Móvil · Elemento menú", widthDp = 300)
@Composable
private fun MovilElementoMenuNochePreview() = VistaPrevia(modoNoche = true, relleno = 0.dp) { MuestrasMovilElementoMenu() }

@Composable
private fun MuestraMovilMenuLateral() {
    var seleccionado by remember { mutableStateOf(Navegacion.inicio.clave) }
    MovilMenuLateral(
        nombre = "Laura Martínez",
        rol = "Agente",
        seleccionado = seleccionado,
        onSeleccionar = { seleccionado = it.clave },
        onCerrarSesion = {},
        modifier = Modifier.height(780.dp),
    )
}

@Preview(name = "Día", group = "Móvil · Menú lateral")
@Composable
private fun MovilMenuLateralDiaPreview() = VistaPrevia(relleno = 0.dp) { MuestraMovilMenuLateral() }

@Preview(name = "Noche", group = "Móvil · Menú lateral")
@Composable
private fun MovilMenuLateralNochePreview() = VistaPrevia(modoNoche = true, relleno = 0.dp) { MuestraMovilMenuLateral() }

@Composable
private fun MuestrasMovilTarjetaSeccion() {
    MovilTarjetaSeccion(
        titulo = "Próximo turno",
        texto = "Mañana, 14 de diciembre · 06:00 – 14:00 · Grupo A",
    )
    MovilTarjetaSeccion(titulo = "Con contenido propio") {
        Text("Cualquier contenido dentro de la tarjeta.", style = PlTema.tipografia.cuerpo, color = PlTema.colores.textPrimary)
        Boton("Ver calendario", onClick = {})
    }
}

@Preview(name = "Día", group = "Móvil · Tarjeta sección", widthDp = 390)
@Composable
private fun MovilTarjetaSeccionDiaPreview() = VistaPrevia { MuestrasMovilTarjetaSeccion() }

@Preview(name = "Noche", group = "Móvil · Tarjeta sección", widthDp = 390)
@Composable
private fun MovilTarjetaSeccionNochePreview() = VistaPrevia(modoNoche = true) { MuestrasMovilTarjetaSeccion() }
