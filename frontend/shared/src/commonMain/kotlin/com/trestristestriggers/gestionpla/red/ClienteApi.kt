package com.trestristestriggers.gestionpla.red

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

sealed class FalloApi(mensaje: String) : Exception(mensaje)

class ErrorApi(val codigo: String, mensaje: String) : FalloApi(mensaje)

class SinConexion : FalloApi("No hay conexión con el servidor. Inténtalo otra vez")

class ClienteApi(private val urlBase: String, motor: HttpClientEngine? = null) {
    var token: String? = null

    var alCaducar: () -> Unit = {}

    private val formato = Json { ignoreUnknownKeys = true }

    private val configuracion: HttpClientConfig<*>.() -> Unit = {
        install(ContentNegotiation) { json(formato) }
        install(HttpTimeout) {
            connectTimeoutMillis = 5_000
            requestTimeoutMillis = 15_000
        }
    }

    private val cliente =
        if (motor == null) HttpClient(configuracion) else HttpClient(motor, configuracion)

    suspend inline fun <reified R> get(ruta: String): R = pedir(HttpMethod.Get, ruta).body()

    suspend inline fun <reified R> post(ruta: String): R = pedir(HttpMethod.Post, ruta).body()

    suspend inline fun <reified C : Any, reified R> post(ruta: String, cuerpo: C): R =
        pedir(HttpMethod.Post, ruta) {
            contentType(ContentType.Application.Json)
            setBody(cuerpo)
        }.body()

    suspend fun pedir(
        metodo: HttpMethod,
        ruta: String,
        preparar: HttpRequestBuilder.() -> Unit = {},
    ): HttpResponse {
        val enviado = token
        val respuesta = try {
            cliente.request(urlBase + ruta) {
                method = metodo
                enviado?.let { bearerAuth(it) }
                preparar()
            }
        } catch (e: IOException) {
            throw SinConexion()
        }
        if (respuesta.status.isSuccess()) return respuesta

        val error = leerError(respuesta.bodyAsText())
        // Si se ha vuelto a entrar, el que ha caducado es el token antiguo
        if (error.codigo == "NO_AUTENTICADO" && enviado == token) alCaducar()
        throw ErrorApi(error.codigo, error.mensaje)
    }

    private fun leerError(texto: String): CuerpoError =
        try {
            formato.decodeFromString(texto)
        } catch (e: SerializationException) {
            CuerpoError("ERROR_INTERNO", "El servidor ha fallado. Inténtalo más tarde")
        }
}

@Serializable
private data class CuerpoError(val codigo: String, val mensaje: String)