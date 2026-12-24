package com.trestristestriggers.gestionpla.ui.inicio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.componentes.MovilTarjetaSeccion
import com.trestristestriggers.gestionpla.ui.componentes.TarjetaAgente
import com.trestristestriggers.gestionpla.ui.tema.TemaGestionPla
import androidx.compose.foundation.lazy.items
import com.trestristestriggers.gestionpla.ui.componentes.Boton

// Solo el contenido: las barras las pone PantallaBase
@Composable
fun PantallaInicio(modifier: Modifier = Modifier, inicio: RespuestaInicio? = null, onVerPerfil: () -> Unit = {}, foto: ByteArray? = null) {
    Column (
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
            ){
        MovilTarjetaSeccion(titulo = "Agente") {
            val usuario = inicio?.usuario

            if (usuario == null) {
                Text("Sin datos del agente")
            } else {
                TarjetaAgente(
                    nombre = "${usuario.nombre} ${usuario.apellidos}",
                    nip = usuario.nip,
                    grupo = inicio?.grupo?.nombre ?: "Sin grupo",
                    tamanoAvatar = 100.dp,
                    conBorde = false,
                    foto = foto
                )

                Boton(texto = "Ver perfil", onClick = onVerPerfil)
            }
        }

        MovilTarjetaSeccion(
            titulo = "Horario",
        ) {
            Column {
                Text("Jornada actual")
                val actual = inicio?.jornadaActual
                Text(
                    if (actual == null) {
                        "No hay un horario en curso"
                    }else{
                        "${actual.turno.nombre}: ${actual.turno.horaInicio} - ${actual.turno.horaFin}"
                    }
                )

                Spacer(Modifier.height(8.dp))

                Text("Proxima jornada")
                val proxima = inicio?.proximaJornada
                Text(
                    if (proxima == null) {
                        "No hay proxima jornada generada"
                    }else{
                        "${proxima.fecha}: ${proxima.turno.nombre}, " +
                                "${proxima.turno.horaInicio} - ${proxima.turno.horaFin}"
                    }
                )
            }
        }
        MovilTarjetaSeccion(
            titulo = "Agentes en servicio",
            modifier = Modifier.weight(1f),
        ){
            val companeros = inicio?.companeros.orEmpty()

            if (companeros.isEmpty()){
                Text("No hay compañeros de servicio")
            }else{
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)){
                    items(companeros){ companero ->
                        TarjetaAgente(
                            nombre = "${companero.nombre} ${companero.apellidos}",
                            nip = companero.nip
                        )
                    }
                }
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun PantallaInicioPreview() {
    TemaGestionPla {
        PantallaInicio()
    }
}
