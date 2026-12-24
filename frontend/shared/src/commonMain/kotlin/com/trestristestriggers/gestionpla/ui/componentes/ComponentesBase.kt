package com.trestristestriggers.gestionpla.ui.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.tema.PlTema
import com.trestristestriggers.gestionpla.ui.tema.Rotulo
import com.trestristestriggers.gestionpla.ui.tema.TamanoLetra
import com.trestristestriggers.gestionpla.ui.tema.VistaPrevia

enum class Turno(val etiqueta: String) {
    Manana("Mañana"),
    Tarde("Tarde"),
    Noche("Noche"),
    Libre("Libre"),
}

@Composable
fun Turno(
    turno: Turno,
    modifier: Modifier = Modifier,
    texto: String = turno.etiqueta,
) {
    val c = PlTema.colores
    val (fondo, colorTexto) = when (turno) {
        Turno.Manana -> c.turnoManana to c.brandNavy
        Turno.Tarde -> c.turnoTarde to c.textOnBrand
        Turno.Noche -> c.turnoNoche to c.textOnBrand
        Turno.Libre -> c.primary to c.textOnBrand
    }
    val forma = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 96.dp)
            .clip(forma)
            .background(fondo)
            .border(2.dp, c.accentGold, forma)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto,
            style = PlTema.tipografia.cuerpoPequeno.copy(fontWeight = FontWeight.Medium),
            color = colorTexto,
            maxLines = 1,
        )
    }
}

enum class TipoBoton { Primario, Secundario, Peligro, Aprobar }

enum class TamanoBoton { Normal, Pequeno }

@Composable
fun Boton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tipo: TipoBoton = TipoBoton.Primario,
    tamano: TamanoBoton = TamanoBoton.Normal,
    habilitado: Boolean = true,
) {
    val c = PlTema.colores
    val (fondo, borde, colorTexto) = when (tipo) {
        TipoBoton.Primario -> Triple(c.primary, c.accentGold, c.textOnBrand)
        TipoBoton.Secundario -> Triple(Color.Transparent, c.borderStrong, c.textPrimary)
        TipoBoton.Peligro -> Triple(Color.Transparent, c.error, c.error)
        TipoBoton.Aprobar -> Triple(c.success, c.success, c.textOnBrand)
    }
    val forma = CircleShape
    val base = modifier
        .alpha(if (habilitado) 1f else 0.45f)
        .clip(forma)
        .background(fondo)
        .border(2.dp, borde, forma)
        .clickable(enabled = habilitado, role = Role.Button, onClick = onClick)
    val (relleno, estilo) = when (tamano) {
        TamanoBoton.Normal -> Modifier
            .defaultMinSize(minWidth = 200.dp)
            .padding(horizontal = 32.dp, vertical = 13.dp) to PlTema.tipografia.boton
        TamanoBoton.Pequeno -> Modifier
            .padding(horizontal = 16.dp, vertical = 7.dp) to PlTema.tipografia.etiqueta
    }
    Box(modifier = base.then(relleno), contentAlignment = Alignment.Center) {
        Text(text = texto, style = estilo, color = colorTexto, maxLines = 1)
    }
}

private val FondoAvatar = Color(0xFFE9DDFC)
private val IconoAvatar = Color(0xFF6B3FA0)

@Composable
fun Avatar(
    modifier: Modifier = Modifier,
    tamano: Dp = 56.dp,
) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(FondoAvatar),
    ) {
        Icono(
            icono = PlIcono.Usuario,
            contentDescription = null,
            tamano = tamano * 0.5714f,
            tinte = IconoAvatar,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = tamano * 0.1786f),
        )
    }
}

@Composable
fun Interruptor(
    activado: Boolean,
    onCambio: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
) {
    val c = PlTema.colores
    val colorActivado = if (PlTema.modoNoche) c.primaryHover else c.brandNavy
    val fondo by animateColorAsState(if (activado) colorActivado else c.borderStrong)
    val desplazamiento by animateDpAsState(if (activado) 24.dp else 4.dp)
    Box(
        modifier = modifier
            .alpha(if (habilitado) 1f else 0.45f)
            .size(width = 52.dp, height = 32.dp)
            .clip(CircleShape)
            .background(fondo)
            .toggleable(
                value = activado,
                enabled = habilitado,
                role = Role.Switch,
                onValueChange = onCambio,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = desplazamiento)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}

@Composable
fun Campo(
    etiqueta: String,
    valor: String,
    onValorCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    oculto: Boolean = false,
    habilitado: Boolean = true,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    lineas: Int = 1,
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    val interaccion = remember { MutableInteractionSource() }
    val enfocado by interaccion.collectIsFocusedAsState()
    val forma = RoundedCornerShape(8.dp)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = etiqueta, style = t.etiqueta, color = c.textPrimary)
        BasicTextField(
            value = valor,
            onValueChange = onValorCambio,
            enabled = habilitado,
            singleLine = lineas == 1,
            minLines = lineas,
            textStyle = t.cuerpo.copy(color = c.textPrimary),
            cursorBrush = SolidColor(c.primary),
            visualTransformation = if (oculto) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (oculto) KeyboardType.Password else tipoTeclado,
            ),
            interactionSource = interaccion,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { campo ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(forma)
                        .background(c.surface)
                        .border(
                            width = if (enfocado) 2.dp else 1.dp,
                            color = if (enfocado) c.focus else c.borderStrong,
                            shape = forma,
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    if (valor.isEmpty()) {
                        Text(text = placeholder, style = t.cuerpo, color = c.textSecondary, maxLines = 1)
                    }
                    campo()
                }
            },
        )
    }
}

@Composable
fun CampoAcceso(
    valor: String,
    onValorCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Introduzca NIP",
    icono: PlIcono = PlIcono.Usuario,
    oculto: Boolean = false,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    onIntro: () -> Unit = {}
) {
    val c = PlTema.colores
    val estilo = PlTema.tipografia.cuerpoDestacado
    val forma = RoundedCornerShape(10.dp)
    var visible by remember { mutableStateOf(false) }
    BasicTextField(
        value = valor,
        onValueChange = onValorCambio,
        singleLine = true,
        textStyle = estilo.copy(color = c.textOnBrand),
        cursorBrush = SolidColor(c.textOnBrand),
        visualTransformation = if (oculto && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (oculto) KeyboardType.Password else tipoTeclado,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions { onIntro() },
        modifier = modifier,
        decorationBox = { campo ->
            Row(
                modifier = Modifier
                    .height(58.dp)
                    .clip(forma)
                    .background(c.primary)
                    .border(2.dp, c.accentGold, forma)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icono(icono, contentDescription = null, tinte = c.iconOnBrand)
                Box(Modifier.weight(1f)) {
                    if (valor.isEmpty()) {
                        Text(text = placeholder, style = estilo, color = c.textOnBrand, maxLines = 1)
                    }
                    campo()
                }
                if (oculto) {
                    Icono(
                        icono = if (visible) PlIcono.OjoTachado else PlIcono.Ojo,
                        contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { visible = !visible }
                            .padding(8.dp),
                        tinte = c.iconOnBrand,
                    )
                }
            }
        },
    )
}

@Composable
fun Insignia(numero: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(PlTema.colores.accentGold)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = numero,
            style = PlTema.tipografia.detalle.copy(fontWeight = FontWeight.Bold),
            color = PlTema.colores.brandNavy,
            maxLines = 1,
        )
    }
}

@Composable
fun SelectorTamanoLetra(
    seleccionado: TamanoLetra,
    onSeleccionar: (TamanoLetra) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = PlTema.colores
    val base = PlTema.tipografia.cuerpo
    val forma = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        TamanoLetra.entries.forEach { tamano ->
            val activo = tamano == seleccionado
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .height(44.dp)
                    .clip(forma)
                    .background(if (activo) c.primaryHover else c.surface)
                    .border(
                        width = if (activo) 2.dp else 1.dp,
                        color = if (activo) c.accentGold else c.textPrimary.copy(alpha = 0.6f),
                        shape = forma,
                    )
                    .selectable(
                        selected = activo,
                        role = Role.RadioButton,
                        onClick = { onSeleccionar(tamano) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tamano.etiqueta,
                    style = base.copy(
                        fontSize = tamano.tamanoMuestra,
                        fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (activo) c.textOnBrand else c.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MuestrasPillTurno() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Turno.entries.forEach { Turno(it) }
    }
}

@Preview(name = "Día", group = "Pill turno")
@Composable
private fun PillTurnoDiaPreview() = VistaPrevia { MuestrasPillTurno() }

@Preview(name = "Noche", group = "Pill turno")
@Composable
private fun PillTurnoNochePreview() = VistaPrevia(modoNoche = true) { MuestrasPillTurno() }

@Composable
private fun MuestrasBoton() {
    TamanoBoton.entries.forEach { tamano ->
        Rotulo("Tamaño ${tamano.name}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TipoBoton.entries.forEach { tipo ->
                Boton(tipo.name, onClick = {}, tipo = tipo, tamano = tamano)
            }
        }
    }
    Rotulo("Deshabilitado")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Boton("Primario", onClick = {}, habilitado = false)
        Boton("Secundario", onClick = {}, tipo = TipoBoton.Secundario, habilitado = false)
    }
}

@Preview(name = "Día", group = "Botón")
@Composable
private fun BotonDiaPreview() = VistaPrevia { MuestrasBoton() }

@Preview(name = "Noche", group = "Botón")
@Composable
private fun BotonNochePreview() = VistaPrevia(modoNoche = true) { MuestrasBoton() }

@Preview(name = "Letra grande", group = "Botón")
@Composable
private fun BotonGrandePreview() = VistaPrevia(tamanoLetra = TamanoLetra.Grande) { MuestrasBoton() }

@Composable
private fun MuestrasAvatar() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar()
    }
}

@Preview(name = "Día", group = "Avatar")
@Composable
private fun AvatarDiaPreview() = VistaPrevia { MuestrasAvatar() }

@Preview(name = "Noche", group = "Avatar")
@Composable
private fun AvatarNochePreview() = VistaPrevia(modoNoche = true) { MuestrasAvatar() }

@Composable
private fun MuestrasInterruptor() {
    var activado by remember { mutableStateOf(true) }
    var desactivado by remember { mutableStateOf(false) }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Interruptor(activado, onCambio = { activado = it })
        Interruptor(desactivado, onCambio = { desactivado = it })
    }
}

@Preview(name = "Día", group = "Interruptor")
@Composable
private fun InterruptorDiaPreview() = VistaPrevia { MuestrasInterruptor() }

@Preview(name = "Noche", group = "Interruptor")
@Composable
private fun InterruptorNochePreview() = VistaPrevia(modoNoche = true) { MuestrasInterruptor() }

@Composable
private fun MuestrasCampo() {
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("964 56 00 00") }
    var clave by remember { mutableStateOf("secreto") }
    Campo("Nombre", nombre, onValorCambio = { nombre = it }, placeholder = "Escribe el nombre")
    Campo("Teléfono", telefono, onValorCambio = { telefono = it }, tipoTeclado = KeyboardType.Phone)
    Campo("Contraseña", clave, onValorCambio = { clave = it }, oculto = true)
    Campo("Deshabilitado", "No editable", onValorCambio = {}, habilitado = false)
}

@Preview(name = "Día", group = "Campo", widthDp = 380)
@Composable
private fun CampoDiaPreview() = VistaPrevia { MuestrasCampo() }

@Preview(name = "Noche", group = "Campo", widthDp = 380)
@Composable
private fun CampoNochePreview() = VistaPrevia(modoNoche = true) { MuestrasCampo() }

@Composable
private fun MuestrasCampoAcceso() {
    var nip by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("1234") }
    CampoAcceso(nip, onValorCambio = { nip = it })
    CampoAcceso(
        clave,
        onValorCambio = { clave = it },
        placeholder = "Contraseña",
        icono = PlIcono.Llave,
        oculto = true,
        tipoTeclado = KeyboardType.Password,
    )
}

@Preview(name = "Día", group = "Campo de acceso", widthDp = 380)
@Composable
private fun CampoAccesoDiaPreview() = VistaPrevia { MuestrasCampoAcceso() }

@Preview(name = "Noche", group = "Campo de acceso", widthDp = 380)
@Composable
private fun CampoAccesoNochePreview() = VistaPrevia(modoNoche = true) { MuestrasCampoAcceso() }

@Composable
private fun MuestrasInsignia() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Insignia("3")
        Insignia("12")
        Insignia("99+")
    }
}

@Preview(name = "Día", group = "Insignia")
@Composable
private fun InsigniaDiaPreview() = VistaPrevia { MuestrasInsignia() }

@Preview(name = "Noche", group = "Insignia")
@Composable
private fun InsigniaNochePreview() = VistaPrevia(modoNoche = true) { MuestrasInsignia() }

@Composable
private fun MuestrasSelectorTamanoLetra() {
    var tamano by remember { mutableStateOf(TamanoLetra.Normal) }
    SelectorTamanoLetra(tamano, onSeleccionar = { tamano = it })
}

@Preview(name = "Día", group = "Selector tamaño de letra")
@Composable
private fun SelectorTamanoLetraDiaPreview() = VistaPrevia { MuestrasSelectorTamanoLetra() }

@Preview(name = "Noche", group = "Selector tamaño de letra")
@Composable
private fun SelectorTamanoLetraNochePreview() = VistaPrevia(modoNoche = true) { MuestrasSelectorTamanoLetra() }
