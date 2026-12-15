package com.trestristestriggers.gestionpla.ui.calendario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.componentes.Boton
import com.trestristestriggers.gestionpla.ui.componentes.CalendarioMensual
import com.trestristestriggers.gestionpla.ui.componentes.Fecha
import com.trestristestriggers.gestionpla.ui.componentes.MesCalendario
import com.trestristestriggers.gestionpla.ui.componentes.TurnoDia
import com.trestristestriggers.gestionpla.ui.componentes.turnoSemanal
import com.trestristestriggers.gestionpla.ui.tema.Rotulo
import com.trestristestriggers.gestionpla.ui.tema.TemaGestionPla

// Solo el contenido: las barras las pone PantallaBase
@Composable
fun PantallaCalendario(modifier: Modifier = Modifier) {
    Column (modifier = modifier.fillMaxSize().padding(16.dp)) {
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


}

private fun turnoDeEjemplo(fecha: Fecha): TurnoDia = TurnoDia(turnoSemanal(fecha, Fecha(2026, 11, 2)))

@Preview (showBackground = true)
@Composable
fun PantallaCalendarioPreview() {
    TemaGestionPla {
        PantallaCalendario()
    }
}
