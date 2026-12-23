package com.trestristestriggers.gestionpla.ui.perfil

import com.trestristestriggers.gestionpla.red.ClienteApi
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod

class PerfilApi(private val cliente: ClienteApi) {

    suspend fun obtenerFicha(usuarioId: Long): FichaPerfil {
        return cliente.get("/api/usuarios/$usuarioId")
    }

    suspend fun obtenerFoto(usuarioId: Long): ByteArray {
        return cliente.get("/api/usuarios/$usuarioId/foto")
    }

    suspend fun cambiarFoto(foto: ByteArray) {
        cliente.pedir(HttpMethod.Put, "/api/yo/foto") {
            setBody(
                MultiPartFormDataContent(
                    formData {
                        append("archivo", foto, Headers.build {
                            append(HttpHeaders.ContentDisposition, "filename=\"foto\"")
                            append(HttpHeaders.ContentType, "application/octet-stream")
                        })
                    }
                )
            )
        }
    }
}