package com.trestristestriggers.gestionpla.ui.perfil

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.io.IOException
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter
import androidx.compose.material3.Text

@Composable
actual fun SelectorFoto(onFoto: (ByteArray) -> Unit) {
    var error by remember { mutableStateOf<String?>(null) }

    Column {
        Button(onClick = {
            error = null
            val selector = JFileChooser()
            selector.fileFilter = FileNameExtensionFilter(
                "Imágenes", "jpg", "jpeg", "png", "gif", "bmp"
            )

            if (selector.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                try {
                    val archivo = selector.selectedFile
                    if (archivo.length() > 10 * 1024 * 1024) {
                        error = "La imagen supera los 10 MB"
                    } else {
                        onFoto(archivo.readBytes())
                    }
                } catch (e: IOException) {
                    error = "No se ha podido leer el archivo"
                }
            }
        }) {
            Text("Cambiar foto")
        }

        error?.let { Text(it) }
    }
}