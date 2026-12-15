package com.trestristestriggers.gestionpla.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.tema.Colores
import com.trestristestriggers.gestionpla.ui.tema.PlTema
import com.trestristestriggers.gestionpla.ui.tema.Rotulo
import com.trestristestriggers.gestionpla.ui.tema.VistaPrevia

data class Fecha(val anio: Int, val mes: Int, val dia: Int)

data class MesCalendario(val anio: Int, val mes: Int) {
    init {
        require(mes in 1..12) { "El mes debe estar entre 1 y 12" }
    }

    val nombre: String get() = NombresMeses[mes - 1]

    val titulo: String get() = "$nombre $anio"

    val dias: Int get() = diasDelMes(anio, mes)

    fun anterior(): MesCalendario = if (mes == 1) MesCalendario(anio - 1, 12) else MesCalendario(anio, mes - 1)

    fun siguiente(): MesCalendario = if (mes == 12) MesCalendario(anio + 1, 1) else MesCalendario(anio, mes + 1)

    fun contiene(fecha: Fecha): Boolean = fecha.anio == anio && fecha.mes == mes
}

val Fecha.mesCalendario: MesCalendario get() = MesCalendario(anio, mes)

data class TurnoDia(val turno: Turno, val texto: String = turno.horario)

val Turno.horario: String
    get() = when (this) {
        Turno.Manana -> "06–14"
        Turno.Tarde -> "14–22"
        Turno.Noche -> "22–06"
        Turno.Libre -> "Libre"
    }

val CicloTurnos = listOf(Turno.Manana, Turno.Libre, Turno.Tarde, Turno.Libre, Turno.Noche, Turno.Libre)

fun turnoSemanal(fecha: Fecha, inicioCiclo: Fecha): Turno {
    val lunesInicio = diasDesdeEpoca(inicioCiclo) - diaSemanaLunesCero(inicioCiclo)
    val semanas = (diasDesdeEpoca(fecha) - lunesInicio).floorDiv(7)
    return CicloTurnos[semanas.mod(CicloTurnos.size)]
}

private fun diasDesdeEpoca(fecha: Fecha): Int {
    val y = if (fecha.mes <= 2) fecha.anio - 1 else fecha.anio
    val era = y.floorDiv(400)
    val anioEra = y - era * 400
    val diaAnio = (153 * ((fecha.mes + 9) % 12) + 2) / 5 + fecha.dia - 1
    val diaEra = anioEra * 365 + anioEra / 4 - anioEra / 100 + diaAnio
    return era * 146097 + diaEra - 719468
}

private val NombresMeses = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
)

private val DiasSemana = listOf("LUN", "MAR", "MIE", "JUE", "VIE", "SAB", "DOM")

private fun esBisiesto(anio: Int) = (anio % 4 == 0 && anio % 100 != 0) || anio % 400 == 0

private fun diasDelMes(anio: Int, mes: Int) = when (mes) {
    2 -> if (esBisiesto(anio)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

private fun diaSemanaLunesCero(fecha: Fecha): Int {
    val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    val y = if (fecha.mes < 3) fecha.anio - 1 else fecha.anio
    val domingoCero = (y + y / 4 - y / 100 + y / 400 + t[fecha.mes - 1] + fecha.dia) % 7
    return (domingoCero + 6) % 7
}

private fun semanasDelMes(mes: MesCalendario): List<List<Fecha>> {
    val desfase = diaSemanaLunesCero(Fecha(mes.anio, mes.mes, 1))
    val anterior = mes.anterior()
    val siguiente = mes.siguiente()
    return List(6) { semana ->
        List(7) { columna ->
            val numero = semana * 7 + columna - desfase + 1
            when {
                numero < 1 -> Fecha(anterior.anio, anterior.mes, anterior.dias + numero)
                numero > mes.dias -> Fecha(siguiente.anio, siguiente.mes, numero - mes.dias)
                else -> Fecha(mes.anio, mes.mes, numero)
            }
        }
    }
}

private fun coloresTurno(turno: Turno, c: Colores): Pair<Color, Color> = when (turno) {
    Turno.Manana -> c.turnoManana to c.brandNavy
    Turno.Tarde -> c.turnoTarde to c.textOnBrand
    Turno.Noche -> c.turnoNoche to c.textOnBrand
    Turno.Libre -> c.primary to c.textOnBrand
}

@Composable
fun SelectorMes(
    mes: MesCalendario,
    onCambiarMes: (MesCalendario) -> Unit,
    modifier: Modifier = Modifier,
    tamanoBoton: Dp = 36.dp,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BotonMes(PlIcono.ChevronIzquierda, "Mes anterior", tamanoBoton) { onCambiarMes(mes.anterior()) }
        Text(
            text = mes.titulo,
            modifier = Modifier.weight(1f),
            style = PlTema.tipografia.tituloBarra.copy(fontWeight = FontWeight.Bold),
            color = PlTema.colores.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        BotonMes(PlIcono.ChevronDerecha, "Mes siguiente", tamanoBoton) { onCambiarMes(mes.siguiente()) }
    }
}

@Composable
private fun BotonMes(icono: PlIcono, descripcion: String, tamano: Dp, onClick: () -> Unit) {
    val c = PlTema.colores
    Box(
        modifier = Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(c.surface)
            .border(1.dp, c.border, CircleShape)
            .clickable(role = Role.Button, onClickLabel = descripcion, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icono(icono, contentDescription = descripcion, tamano = 16.dp, tinte = c.textPrimary)
    }
}

@Composable
fun CalendarioMensual(
    mes: MesCalendario,
    onCambiarMes: (MesCalendario) -> Unit,
    modifier: Modifier = Modifier,
    hoy: Fecha? = null,
    turnos: (Fecha) -> TurnoDia? = { null },
    onDiaClick: ((Fecha) -> Unit)? = null,
    mostrarLeyenda: Boolean = true,
    textoAyuda: String? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SelectorMes(mes, onCambiarMes)
        CuadriculaMes(mes, hoy, turnos, onDiaClick)
        if (mostrarLeyenda) LeyendaTurnos(Modifier.fillMaxWidth())
        if (textoAyuda != null) {
            Text(
                text = textoAyuda,
                modifier = Modifier.fillMaxWidth(),
                style = PlTema.tipografia.detalle,
                color = PlTema.colores.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun CuadriculaMes(
    mes: MesCalendario,
    hoy: Fecha? = null,
    turnos: (Fecha) -> TurnoDia? = { null },
    onDiaClick: ((Fecha) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val c = PlTema.colores
    val forma = RoundedCornerShape(10.dp)
    val semanas = remember(mes) { semanasDelMes(mes) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            .background(c.surface)
            .border(1.dp, c.border, forma)
            .padding(1.dp),
    ) {
        CabeceraDiasSemana()
        semanas.forEachIndexed { indiceSemana, semana ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                semana.forEachIndexed { columna, fecha ->
                    CeldaDia(
                        fecha = fecha,
                        delMes = mes.contiene(fecha),
                        esHoy = fecha == hoy,
                        turno = turnos(fecha),
                        bordeDerecho = columna < 6,
                        bordeInferior = indiceSemana < semanas.lastIndex,
                        onClick = onDiaClick?.let { { it(fecha) } },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun CabeceraDiasSemana() {
    val c = PlTema.colores
    Row(
        Modifier
            .fillMaxWidth()
            .background(c.brandNavy)
            .bordes(c.accentGold, abajo = 3.dp),
    ) {
        DiasSemana.forEach { dia ->
            Text(
                text = dia,
                modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                style = PlTema.tipografia.mini.copy(fontWeight = FontWeight.SemiBold),
                color = c.textOnBrand,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CeldaDia(
    fecha: Fecha,
    delMes: Boolean,
    esHoy: Boolean,
    turno: TurnoDia?,
    bordeDerecho: Boolean,
    bordeInferior: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val c = PlTema.colores
    val t = PlTema.tipografia
    val estiloNumero = t.cuerpoPequeno.copy(fontWeight = FontWeight.SemiBold)
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 74.dp)
            .background(if (delMes) c.surface else c.backgroundSubtle)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .bordes(
                c.border,
                fin = if (bordeDerecho) 1.dp else 0.dp,
                abajo = if (bordeInferior) 1.dp else 0.dp,
            )
            .padding(horizontal = 3.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (esHoy) {
            Text(
                text = fecha.dia.toString(),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(c.accentGold)
                    .padding(horizontal = 7.dp),
                style = estiloNumero,
                color = c.brandNavy,
            )
        } else {
            Text(
                text = fecha.dia.toString(),
                style = estiloNumero,
                color = if (delMes) c.textPrimary else c.textDisabled,
            )
        }
        if (turno != null) {
            PillTurnoDia(
                turno = turno,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (delMes) Modifier else Modifier.alpha(0.6f)),
            )
        }
    }
}

@Composable
private fun PillTurnoDia(turno: TurnoDia, modifier: Modifier = Modifier) {
    val c = PlTema.colores
    val mini = PlTema.tipografia.mini
    val (fondo, colorTexto) = coloresTurno(turno.turno, c)
    val forma = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 28.dp)
            .clip(forma)
            .background(fondo)
            .border(2.dp, c.accentGold, forma)
            .padding(horizontal = 4.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = turno.texto,
            style = mini.copy(fontWeight = FontWeight.Medium, fontSize = mini.fontSize * (10f / 11f)),
            color = colorTexto,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun LeyendaTurnos(modifier: Modifier = Modifier) {
    val c = PlTema.colores
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Turno.entries.forEach { turno ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val forma = RoundedCornerShape(3.dp)
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(forma)
                        .background(coloresTurno(turno, c).first)
                        .border(1.5.dp, c.accentGold, forma),
                )
                Text(turno.etiqueta, style = PlTema.tipografia.detalle, color = c.textSecondary)
            }
        }
    }
}

private fun turnoDeEjemplo(fecha: Fecha): TurnoDia = TurnoDia(turnoSemanal(fecha, Fecha(2026, 11, 2)))

@Composable
private fun MuestraCalendarioMensual() {
    var mes by remember { mutableStateOf(MesCalendario(2026, 11)) }
    var pulsado by remember { mutableStateOf<Fecha?>(null) }
    CalendarioMensual(
        mes = mes,
        onCambiarMes = { mes = it },
        hoy = Fecha(2026, 11, 2),
        turnos = ::turnoDeEjemplo,
        onDiaClick = { pulsado = it },
        textoAyuda = "Pulsa un día para ver su semana en Horario semanal",
    )
    pulsado?.let { Rotulo("Día pulsado: ${it.dia}/${it.mes}/${it.anio}") }
}

@Preview(name = "Día", group = "Calendario mensual", widthDp = 402)
@Composable
private fun CalendarioMensualDiaPreview() = VistaPrevia(relleno = 12.dp) { MuestraCalendarioMensual() }

@Preview(name = "Noche", group = "Calendario mensual", widthDp = 402)
@Composable
private fun CalendarioMensualNochePreview() = VistaPrevia(modoNoche = true, relleno = 12.dp) { MuestraCalendarioMensual() }

@Preview(name = "Escritorio", group = "Calendario mensual", widthDp = 1142)
@Composable
private fun CalendarioMensualEscritorioPreview() = VistaPrevia {
    var mes by remember { mutableStateOf(MesCalendario(2026, 11)) }
    CalendarioMensual(
        mes = mes,
        onCambiarMes = { mes = it },
        hoy = Fecha(2026, 11, 2),
        turnos = { fecha ->
            val base = turnoDeEjemplo(fecha)
            if (base.turno == Turno.Libre) base else base.copy(texto = "${base.turno.etiqueta} ${base.texto}")
        },
    )
}

@Preview(name = "Selector de mes", group = "Calendario mensual", widthDp = 402)
@Composable
private fun SelectorMesPreview() = VistaPrevia {
    var mes by remember { mutableStateOf(MesCalendario(2026, 11)) }
    SelectorMes(mes, onCambiarMes = { mes = it })
}

@Preview(name = "Leyenda", group = "Calendario mensual", widthDp = 402)
@Composable
private fun LeyendaTurnosPreview() = VistaPrevia { LeyendaTurnos(Modifier.fillMaxWidth()) }
