package com.trestristestriggers.gestionpla.ui.inicio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.componentes.Boton
import com.trestristestriggers.gestionpla.ui.componentes.MovilTarjetaSeccion
import com.trestristestriggers.gestionpla.ui.componentes.TarjetaAgente
import com.trestristestriggers.gestionpla.ui.componentes.Turno
import com.trestristestriggers.gestionpla.ui.tema.TemaGestionPla
import gestionpla.shared.generated.resources.Res

// Solo el contenido: las barras las pone PantallaBase
@Composable
fun PantallaInicio(modifier: Modifier = Modifier) {
    Column (
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
            ){
        MovilTarjetaSeccion(
            titulo = "Agente",
        ){TarjetaAgente(
            nombre = "Sebastián Espuny Radermacher",
            nip = "001",
            grupo = "Grupo 1",
            tamanoAvatar = 100.dp,
            conBorde = false
        )}

        MovilTarjetaSeccion(
            titulo = "Horario",
        ) {
            Column () {
                Text("Horario de esta semana")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Turno(turno = Turno.Manana)
                    Boton(texto = "Fichar", onClick = {})
                }

            Column {
                Text("Horario de la proxima semana")
                Spacer(Modifier.height(8.dp))
                Turno(turno = Turno.Libre)
            }
        }
        }
        MovilTarjetaSeccion(
            titulo = "Agentes en servicio",
            modifier = Modifier.weight(1f),
        ){
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { TarjetaAgente(nombre = "Aitor Ventura Edo", nip = "002", estado = "Activo") }
                item { TarjetaAgente(nombre = "Gustavo Adolfo Casañ Núñez", nip = "003", estado = "Activo") }
                item { TarjetaAgente(nombre = "Irene Bosca Sorribes", nip = "004", estado = "Activo") }
                item { TarjetaAgente(nombre = "Pablo Meneu Martín", nip = "005", estado = "Activo") }
                item { TarjetaAgente(nombre = "David Barreiro García", nip = "006", estado = "Activo") }
                item { TarjetaAgente(nombre = "Iván Ribes Moliner", nip = "007", estado = "Activo") }
                item { TarjetaAgente(nombre = "Carlos Rosado Roldán", nip = "008", estado = "Activo") }
                item { TarjetaAgente(nombre = "Juan Andrés Miranda Díaz", nip = "009", estado = "Activo") }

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
