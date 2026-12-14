package com.trestristestriggers.gestionpla.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.tema.PlTema
import com.trestristestriggers.gestionpla.ui.tema.VistaPrevia

internal val SeparadorCerrarSesion = Color.Black

private val PuntoConectado = Color(0xFF67D494)

@Composable
fun EscritorioBarraTitulo(
    modifier: Modifier = Modifier,
    titulo: String = "Policía Local Almassora — Gestión de servicio",
    onMinimizar: (() -> Unit)? = null,
    onMaximizar: (() -> Unit)? = null,
    onCerrar: (() -> Unit)? = null,
) {
    val c = PlTema.colores
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(c.brandNavyHover)
            .padding(start = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Escudo(tamano = 20.dp)
        Text(titulo, style = PlTema.tipografia.detalle, color = c.textOnBrand, maxLines = 1)
        Spacer(Modifier.weight(1f))
        Row {
            ControlVentana(PlIcono.Minimizar, "Minimizar", onMinimizar)
            ControlVentana(PlIcono.Maximizar, "Maximizar", onMaximizar)
            ControlVentana(PlIcono.Cerrar, "Cerrar", onCerrar)
        }
    }
}

@Composable
private fun ControlVentana(icono: PlIcono, descripcion: String, onClick: (() -> Unit)?) {
    Box(
        modifier = Modifier
            .size(width = 46.dp, height = 34.dp)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Icono(icono, contentDescription = descripcion, tamano = 14.dp, tinte = PlTema.colores.iconOnBrand)
    }
}

@Composable
fun EscritorioElementoMenu(
    elemento: ElementoNavegacion,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = PlTema.colores
    FilaMenuLateral(
        icono = elemento.icono,
        etiqueta = elemento.etiqueta,
        atajo = elemento.atajo,
        activo = activo,
        onClick = onClick,
        modifier = modifier.bordes(c.accentGold, abajo = 2.dp),
    )
}

@Composable
private fun FilaMenuLateral(
    icono: PlIcono,
    etiqueta: String,
    atajo: String?,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (activo) Modifier.background(c.primary) else Modifier)
            .then(modifier)
            .then(if (activo) Modifier.bordes(c.accentGold, inicio = 5.dp) else Modifier)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(start = 18.dp, end = 16.dp, top = 13.dp, bottom = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icono(icono, contentDescription = null, tinte = c.iconOnBrand)
        Text(
            text = etiqueta,
            style = t.cuerpo.copy(fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Normal),
            color = c.textOnBrand,
            maxLines = 1,
        )
        Spacer(Modifier.weight(1f))
        if (atajo != null) Text(atajo, style = t.mini, color = c.textOnBrand, maxLines = 1)
    }
}

@Composable
fun EscritorioBarraLateral(
    nombre: String,
    detalle: String,
    seleccionado: String,
    onSeleccionar: (ElementoNavegacion) -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    elementos: List<ElementoNavegacion> = Navegacion.escritorio,
    ancho: Dp = 250.dp,
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    Column(
        modifier = modifier
            .width(ancho)
            .fillMaxHeight()
            .background(c.brandNavy)
            .bordes(c.accentGold, fin = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .bordes(c.accentGold, abajo = 4.dp)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Escudo(tamano = 46.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(nombre, style = t.cuerpo.copy(fontWeight = FontWeight.Bold), color = c.textOnBrand, maxLines = 1)
                Text(detalle, style = t.mini, color = c.accentGold, maxLines = 1)
            }
        }
        elementos.forEach { e ->
            EscritorioElementoMenu(e, activo = e.clave == seleccionado, onClick = { onSeleccionar(e) })
        }
        Spacer(Modifier.weight(1f))
        FilaMenuLateral(
            icono = PlIcono.CerrarSesion,
            etiqueta = "Cerrar sesión",
            atajo = null,
            activo = false,
            onClick = onCerrarSesion,
            modifier = Modifier.bordes(SeparadorCerrarSesion, arriba = 2.dp),
        )
    }
}

@Composable
fun EscritorioBarraHerramientas(
    titulo: String,
    busqueda: String,
    onBusquedaCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    ruta: String? = null,
    placeholderBusqueda: String = "Buscar agente, grupo…",
    onNotificaciones: () -> Unit = {},
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(c.surface)
            .bordes(c.border, abajo = 1.dp)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (ruta != null) Text(ruta, style = t.detalle, color = c.primary)
            Text(titulo, style = t.tituloSeccion, color = c.textPrimary)
        }
        Spacer(Modifier.weight(1f))
        val formaBuscador = RoundedCornerShape(8.dp)
        BasicTextField(
            value = busqueda,
            onValueChange = onBusquedaCambio,
            singleLine = true,
            textStyle = t.cuerpoPequeno.copy(color = c.textPrimary),
            cursorBrush = SolidColor(c.primary),
            modifier = Modifier.width(260.dp),
            decorationBox = { campo ->
                Row(
                    modifier = Modifier
                        .clip(formaBuscador)
                        .background(c.backgroundContent)
                        .border(1.dp, c.border, formaBuscador)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icono(PlIcono.Buscar, contentDescription = null, tamano = 16.dp, tinte = c.textSecondary)
                    Box(Modifier.weight(1f)) {
                        if (busqueda.isEmpty()) {
                            Text(placeholderBusqueda, style = t.cuerpoPequeno, color = c.textSecondary, maxLines = 1)
                        }
                        campo()
                    }
                }
            },
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .border(1.dp, c.border, CircleShape)
                .clickable(role = Role.Button, onClick = onNotificaciones),
            contentAlignment = Alignment.Center,
        ) {
            Icono(PlIcono.Campana, contentDescription = "Notificaciones", tamano = 18.dp, tinte = c.textPrimary)
        }
    }
}

@Composable
fun EscritorioBarraEstado(
    turnoActual: String,
    rol: String,
    modifier: Modifier = Modifier,
    conectado: Boolean = true,
    version: String = "v1.0",
) {
    val c = PlTema.colores
    val estilo = PlTema.tipografia.mini
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(c.primary)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (conectado) PuntoConectado else c.error),
            )
            Text(
                if (conectado) "Conectado al servidor" else "Sin conexión con el servidor",
                style = estilo,
                color = c.textOnBrand,
            )
        }
        Text(turnoActual, style = estilo, color = c.textOnBrand)
        Spacer(Modifier.weight(1f))
        Text(rol, style = estilo, color = c.textOnBrand)
        Text(version, style = estilo, color = c.textOnBrand)
    }
}

@Preview(name = "Día", group = "Escritorio · Barra título", widthDp = 1280)
@Composable
private fun EscritorioBarraTituloDiaPreview() = VistaPrevia(relleno = 0.dp) { EscritorioBarraTitulo() }

@Preview(name = "Noche", group = "Escritorio · Barra título", widthDp = 1280)
@Composable
private fun EscritorioBarraTituloNochePreview() = VistaPrevia(modoNoche = true, relleno = 0.dp) { EscritorioBarraTitulo() }

@Composable
private fun MuestrasEscritorioElementoMenu() {
    Column(Modifier.width(250.dp)) {
        EscritorioElementoMenu(Navegacion.inicio, activo = true, onClick = {})
        EscritorioElementoMenu(Navegacion.calendario, activo = false, onClick = {})
    }
}

@Preview(name = "Día", group = "Escritorio · Elemento menú")
@Composable
private fun EscritorioElementoMenuDiaPreview() = VistaPrevia { MuestrasEscritorioElementoMenu() }

@Preview(name = "Noche", group = "Escritorio · Elemento menú")
@Composable
private fun EscritorioElementoMenuNochePreview() = VistaPrevia(modoNoche = true) { MuestrasEscritorioElementoMenu() }

@Composable
private fun MuestraEscritorioBarraLateral() {
    var seleccionado by remember { mutableStateOf(Navegacion.inicio.clave) }
    EscritorioBarraLateral(
        nombre = "Laura Martínez",
        detalle = "NIP 10234 · Agente",
        seleccionado = seleccionado,
        onSeleccionar = { seleccionado = it.clave },
        onCerrarSesion = {},
        modifier = Modifier.height(760.dp),
    )
}

@Preview(name = "Día", group = "Escritorio · Barra lateral")
@Composable
private fun EscritorioBarraLateralDiaPreview() = VistaPrevia(relleno = 0.dp) { MuestraEscritorioBarraLateral() }

@Preview(name = "Noche", group = "Escritorio · Barra lateral")
@Composable
private fun EscritorioBarraLateralNochePreview() = VistaPrevia(modoNoche = true, relleno = 0.dp) { MuestraEscritorioBarraLateral() }

@Composable
private fun MuestrasEscritorioBarraHerramientas() {
    var busqueda by remember { mutableStateOf("") }
    EscritorioBarraHerramientas(titulo = "Inicio", busqueda = busqueda, onBusquedaCambio = { busqueda = it })
    EscritorioBarraHerramientas(
        titulo = "Grupos",
        busqueda = "Grupo A",
        onBusquedaCambio = {},
        ruta = "Inicio / Grupos",
    )
}

@Preview(name = "Día", group = "Escritorio · Barra herramientas", widthDp = 1030)
@Composable
private fun EscritorioBarraHerramientasDiaPreview() = VistaPrevia(relleno = 0.dp) { MuestrasEscritorioBarraHerramientas() }

@Preview(name = "Noche", group = "Escritorio · Barra herramientas", widthDp = 1030)
@Composable
private fun EscritorioBarraHerramientasNochePreview() =
    VistaPrevia(modoNoche = true, relleno = 0.dp) { MuestrasEscritorioBarraHerramientas() }

@Composable
private fun MuestrasEscritorioBarraEstado() {
    EscritorioBarraEstado(turnoActual = "Mañana · 06:00 – 14:00", rol = "Agente")
    EscritorioBarraEstado(turnoActual = "Sin turno", rol = "Oficial", conectado = false)
}

@Preview(name = "Día", group = "Escritorio · Barra estado", widthDp = 1280)
@Composable
private fun EscritorioBarraEstadoDiaPreview() = VistaPrevia(relleno = 0.dp) { MuestrasEscritorioBarraEstado() }

@Preview(name = "Noche", group = "Escritorio · Barra estado", widthDp = 1280)
@Composable
private fun EscritorioBarraEstadoNochePreview() = VistaPrevia(modoNoche = true, relleno = 0.dp) { MuestrasEscritorioBarraEstado() }
