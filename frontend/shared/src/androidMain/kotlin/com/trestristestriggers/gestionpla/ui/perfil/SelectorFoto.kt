package com.trestristestriggers.gestionpla.ui.perfil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun SelectorFoto(onFoto: (ByteArray) -> Unit) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }

    val selector = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            error = null

            alcance.launch {
                try {
                    val imagen = withContext(Dispatchers.IO) {
                        contexto.contentResolver.openInputStream(uri)?.use {
                            leerImagen(it)
                        } ?: throw IOException("No se ha podido abrir la imagen")
                    }
                    onFoto(imagen)
                } catch (e: ImagenDemasiadoGrandeException) {
                    error = "La imagen supera los 10 MB"
                } catch (e: IOException) {
                    error = "No se ha podido leer la imagen"
                } catch (e: SecurityException) {
                    error = "No hay permiso para leer la imagen"
                }
            }
        }
    }

    Column {
        Button(onClick = { selector.launch("image/*") }) {
            Text("Cambiar foto")
        }

        error?.let { Text(it) }
    }
}

private class ImagenDemasiadoGrandeException : Exception()

private fun leerImagen(entrada: InputStream): ByteArray {
    val salida = ByteArrayOutputStream()
    val bloque = ByteArray(8192)
    var total = 0

    while (true) {
        val leidos = entrada.read(bloque)
        if (leidos == -1) break

        total += leidos
        if (total > 10 * 1024 * 1024) {
            throw ImagenDemasiadoGrandeException()
        }

        salida.write(bloque, 0, leidos)
    }

    return salida.toByteArray()
}