package com.trestristestriggers.gestionpla.ui.perfil

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import org.jetbrains.compose.resources.decodeToImageBitmap

@Composable
fun PantallaPerfil(ficha: FichaPerfil, foto: ByteArray?) {
    val imagen = remember(foto) {
        foto?.decodeToImageBitmap()
    }

    Column {
        if (imagen != null) {
            Image(
                bitmap = imagen,
                contentDescription = "Foto de perfil",
                modifier = Modifier.size(120.dp)
            )
        } else {
            Text("Sin foto de perfil")
        }

        Spacer(Modifier.height(8.dp))
        Text("${ficha.nombre} ${ficha.apellidos}")
        Spacer(Modifier.height(8.dp))
        Text("NIP: ${ficha.nip}")
        Text("Rango: ${ficha.rango.texto}")
        Text("Función: ${ficha.funcion?.texto ?: "Sin función"}")
        Text("Grupo: ${ficha.grupo?.nombre ?: "Sin grupo"}")
        Text("Correo: ${ficha.correo ?: "Sin correo"}")
    }
}