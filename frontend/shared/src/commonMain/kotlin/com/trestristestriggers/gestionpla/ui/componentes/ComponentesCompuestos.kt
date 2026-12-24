package com.trestristestriggers.gestionpla.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.trestristestriggers.gestionpla.ui.tema.PlTema
import com.trestristestriggers.gestionpla.ui.tema.Rotulo
import com.trestristestriggers.gestionpla.ui.tema.VistaPrevia
import androidx.compose.foundation.Image

@Composable
fun TarjetaAgente(
    nombre: String,
    modifier: Modifier = Modifier,
    nip: String = "",
    grupo: String = "",
    estado: String = "",
    etiquetaNombre: String = "Nombre y apellidos:",
    etiquetaNip: String = "NIP:",
    etiquetaGrupo: String = "Grupo:",
    etiquetaEstado: String = "Estado:",
    conBorde: Boolean = true,
    tamanoAvatar: Dp = 56.dp,
    seleccionada: Boolean = false,
    onClick: (() -> Unit)? = null,
    foto: ByteArray? = null
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    val forma = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .clip(forma)
            .background(if (seleccionada) c.surfaceHover else c.surface)
            .then(
                if (conBorde) {
                    Modifier.border(
                        width = if (seleccionada) 2.dp else 1.dp,
                        color = if (seleccionada) c.accentGold else c.border,
                        shape = forma,
                    )
                } else {
                    Modifier
                }
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val imagen = remember(foto) { foto?.decodeToImageBitmap() }

        if (imagen != null){
            Image(
                bitmap = imagen,
                contentDescription = "Foto de perfil",
                modifier = Modifier.size(tamanoAvatar).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }else{
            Avatar(tamano = tamanoAvatar)
        }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CampoTarjeta(etiquetaNombre, nombre, t.cuerpo)
            if (nip.isNotEmpty()) CampoTarjeta(etiquetaNip, nip, t.cuerpoPequeno)
            if (grupo.isNotEmpty()) CampoTarjeta(etiquetaGrupo, grupo, t.cuerpoPequeno)
            if (estado.isNotEmpty()) CampoTarjeta(etiquetaEstado, estado, t.cuerpoPequeno)
        }
    }
}

@Composable
private fun CampoTarjeta(etiqueta: String, valor: String, estilo: TextStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = etiqueta,
            style = estilo.copy(fontWeight = FontWeight.Bold),
            color = PlTema.colores.textPrimary,
        )
        Text(
            text = valor,
            style = estilo.copy(fontWeight = FontWeight.Normal),
            color = PlTema.colores.textPrimary,
        )
    }
}

@Composable
fun ElementoLista(
    titulo: String,
    subtitulo: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: PlIcono? = PlIcono.Playa,
    insignia: String? = null
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    val forma = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .sombraTarjeta(forma)
            .clip(forma)
            .background(c.surface)
            .border(2.dp, c.accentGold, forma)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(c.backgroundSubtle),
                contentAlignment = Alignment.Center,
            ) {
                Icono(icono, contentDescription = null, tamano = 28.dp, tinte = c.iconActive)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                titulo,
                style = t.cuerpoDestacado,
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitulo != null) {
                Text(
                    subtitulo,
                    style = t.cuerpoPequeno,
                    color = c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (insignia != null) Insignia(insignia)
        Icono(
            PlIcono.ChevronDerecha,
            contentDescription = null,
            tamano = 20.dp,
            tinte = c.iconDefault
        )
    }
}

enum class EstadoFilaGrupo { Normal, Seleccionado, Deshabilitado, Destino }

@Composable
fun FilaGrupo(
    grupo: String,
    contador: String,
    turno: Turno,
    modifier: Modifier = Modifier,
    estado: EstadoFilaGrupo = EstadoFilaGrupo.Normal,
    onClick: (() -> Unit)? = null,
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    val forma = RoundedCornerShape(10.dp)
    val seleccionado = estado == EstadoFilaGrupo.Seleccionado
    val habilitado = estado != EstadoFilaGrupo.Deshabilitado

    val sombra = if (estado == EstadoFilaGrupo.Destino) {
        Modifier.sombra(
            forma,
            c.accentGold.copy(alpha = 0.55f),
            desenfoque = 0.dp,
            extension = 4.dp
        )
    } else {
        Modifier.sombraTarjeta(forma)
    }

    Row(
        modifier = modifier
            .alpha(if (habilitado) 1f else 0.45f)
            .then(sombra)
            .clip(forma)
            .background(if (seleccionado) c.surfaceHover else c.surface)
            .border(if (seleccionado) 3.dp else 2.dp, c.accentGold, forma)
            .then(
                if (onClick != null) Modifier.clickable(enabled = habilitado, onClick = onClick)
                else Modifier
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(grupo, style = t.cuerpoDestacado, color = c.textPrimary, maxLines = 1)
            Text(contador, style = t.cuerpoPequeno, color = c.textSecondary, maxLines = 1)
        }
        Turno(turno)
        Icono(
            icono = if (seleccionado) PlIcono.ChevronDerecha else PlIcono.ChevronIzquierda,
            contentDescription = null,
            tamano = 20.dp,
            tinte = c.iconDefault,
        )
    }
}

@Composable
fun ModalConfirmacion(
    titulo: String,
    texto: String,
    accion: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
    textoCancelar: String = "Cancelar",
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    val forma = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .widthIn(max = 460.dp)
            .sombra(forma, Color(0x4D000000), desenfoque = 60.dp, y = 20.dp)
            .clip(forma)
            .background(c.accentGold),
    ) {
        Column(
            modifier = Modifier
                .padding(top = 5.dp)
                .background(c.surface)
                .padding(start = 30.dp, end = 30.dp, top = 28.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(titulo, style = t.tituloModal, color = c.textPrimary)
            Text(texto, style = t.cuerpo, color = c.textSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
            ) {
                AccionTexto(accion, c.primary, onConfirmar)
                AccionTexto(textoCancelar, c.error, onCancelar)
            }
        }
    }
}

@Composable
private fun AccionTexto(texto: String, color: Color, onClick: () -> Unit) {
    Text(
        text = texto,
        style = PlTema.tipografia.cuerpo.copy(fontWeight = FontWeight.SemiBold),
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
fun DialogoConfirmacion(
    titulo: String,
    texto: String,
    accion: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    textoCancelar: String = "Cancelar",
) {
    Dialog(onDismissRequest = onCancelar) {
        ModalConfirmacion(
            titulo = titulo,
            texto = texto,
            accion = accion,
            onConfirmar = onConfirmar,
            onCancelar = onCancelar,
            textoCancelar = textoCancelar,
        )
    }
}

@Composable
fun Aviso(mensaje: String, modifier: Modifier = Modifier) {
    val c = PlTema.colores
    val forma = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .sombra(forma, Color(0x4D000000), desenfoque = 30.dp, y = 10.dp)
            .clip(forma)
            .background(c.brandNavy)
            .border(2.dp, c.accentGold, forma)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(
            text = mensaje,
            style = PlTema.tipografia.cuerpo.copy(fontWeight = FontWeight.Medium),
            color = c.textOnBrand,
        )
    }
}

@Composable
private fun MuestrasTarjetaAgente() {
    var seleccionada by remember { mutableStateOf(false) }
    Rotulo("Con borde (pulsa para seleccionar)")
    TarjetaAgente(
        nombre = "Laura Martínez Soler",
        nip = "10234",
        grupo = "Grupo A · Mañana",
        seleccionada = seleccionada,
        onClick = { seleccionada = !seleccionada },
    )
    Rotulo("Seleccionada")
    TarjetaAgente(
        nombre = "Carlos Ruiz Pérez",
        nip = "10567",
        grupo = "Grupo B · Tarde",
        seleccionada = true,
    )
    Rotulo("Sin borde, avatar de 40 dp y con estado")
    TarjetaAgente(
        nombre = "Marta Gil Ferrer",
        nip = "10891",
        grupo = "Grupo 2",
        estado = "De vacaciones",
        conBorde = false,
        tamanoAvatar = 40.dp,
    )
}

@Preview(name = "Día", group = "Tarjeta agente", widthDp = 420)
@Composable
private fun TarjetaAgenteDiaPreview() = VistaPrevia { MuestrasTarjetaAgente() }

@Preview(name = "Noche", group = "Tarjeta agente", widthDp = 420)
@Composable
private fun TarjetaAgenteNochePreview() = VistaPrevia(modoNoche = true) { MuestrasTarjetaAgente() }

@Composable
private fun MuestrasElementoLista() {
    ElementoLista("Vacaciones de verano", "Del 1 al 15 de agosto", onClick = {})
    ElementoLista(
        "Cambio de turno",
        "Pendiente de aprobación",
        onClick = {},
        icono = PlIcono.Intercambio,
        insignia = "2",
    )
    ElementoLista(
        "Sin icono",
        "Elemento de lista sin icono a la izquierda",
        onClick = {},
        icono = null
    )
}

@Preview(name = "Día", group = "Elemento lista", widthDp = 420)
@Composable
private fun ElementoListaDiaPreview() = VistaPrevia { MuestrasElementoLista() }

@Preview(name = "Noche", group = "Elemento lista", widthDp = 420)
@Composable
private fun ElementoListaNochePreview() = VistaPrevia(modoNoche = true) { MuestrasElementoLista() }

@Composable
private fun MuestrasFilaGrupo() {
    EstadoFilaGrupo.entries.forEachIndexed { i, estado ->
        Rotulo(estado.name)
        FilaGrupo(
            grupo = "Grupo ${'A' + i}",
            contador = "${6 + i} agentes",
            turno = Turno.entries[i % Turno.entries.size],
            estado = estado,
            onClick = {},
        )
    }
}

@Preview(name = "Día", group = "Fila grupo", widthDp = 420)
@Composable
private fun FilaGrupoDiaPreview() = VistaPrevia { MuestrasFilaGrupo() }

@Preview(name = "Noche", group = "Fila grupo", widthDp = 420)
@Composable
private fun FilaGrupoNochePreview() = VistaPrevia(modoNoche = true) { MuestrasFilaGrupo() }

@Composable
private fun MuestraModalConfirmacion() {
    ModalConfirmacion(
        titulo = "Eliminar agente",
        texto = "¿Seguro que quieres eliminar a este agente? Esta acción no se puede deshacer.",
        accion = "Eliminar",
        onConfirmar = {},
        onCancelar = {},
    )
}

@Preview(name = "Día", group = "Modal confirmación", widthDp = 460)
@Composable
private fun ModalConfirmacionDiaPreview() = VistaPrevia { MuestraModalConfirmacion() }

@Preview(name = "Noche", group = "Modal confirmación", widthDp = 460)
@Composable
private fun ModalConfirmacionNochePreview() =
    VistaPrevia(modoNoche = true) { MuestraModalConfirmacion() }

@Preview(name = "Diálogo", group = "Modal confirmación", widthDp = 460, heightDp = 360)
@Composable
private fun DialogoConfirmacionPreview() = VistaPrevia {
    DialogoConfirmacion(
        titulo = "Cerrar sesión",
        texto = "¿Quieres cerrar la sesión actual?",
        accion = "Cerrar sesión",
        onConfirmar = {},
        onCancelar = {},
    )
}

@Composable
private fun MuestraAviso() {
    Aviso("Solicitud enviada correctamente")
}

@Preview(name = "Día", group = "Aviso", widthDp = 420)
@Composable
private fun AvisoDiaPreview() = VistaPrevia { MuestraAviso() }

@Preview(name = "Noche", group = "Aviso", widthDp = 420)
@Composable
private fun AvisoNochePreview() = VistaPrevia(modoNoche = true) { MuestraAviso() }
