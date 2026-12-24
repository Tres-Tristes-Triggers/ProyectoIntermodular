package com.trestristestriggers.gestionpla.ui.perfil

import com.trestristestriggers.gestionpla.red.ClienteApi
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.client.call.body
import io.ktor.client.request.accept

class PerfilApi(private val cliente: ClienteApi) {

    suspend fun obtenerFicha(usuarioId: Long): FichaPerfil {
        return cliente.get("/api/usuarios/$usuarioId")
    }

    suspend fun obtenerFoto(usuarioId: Long): ByteArray {
        return cliente.pedir(HttpMethod.Get, "/api/usuarios/$usuarioId/foto") {
            accept(ContentType.Image.JPEG)
        }.body()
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