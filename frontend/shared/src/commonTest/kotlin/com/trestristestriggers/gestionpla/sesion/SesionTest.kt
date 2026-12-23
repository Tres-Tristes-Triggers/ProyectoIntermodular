package com.trestristestriggers.gestionpla.sesion

import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.red.ErrorApi
import com.trestristestriggers.gestionpla.red.SinConexion
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException

/** Con un servidor de mentira que contesta como dice docs/api/autenticacion.md. */
class SesionTest {

    private val usuario = """{"id":12,"nip":"10003","nombre":"Pablo","apellidos":"Ejemplo Ficticio",
        "rango":"agente","funcion":null,"grupo":{"id":5,"nombre":"Grupo 1"}}"""

    private class Memoria(var token: String? = null) : AlmacenToken {
        override fun leer() = token
        override fun guardar(token: String?) { this.token = token }
    }

    private fun sesion(
        almacen: AlmacenToken = Memoria(),
        responder: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) = Sesion(ClienteApi("http://prueba", MockEngine { responder(it) }), Dispositivo.ANDROID, almacen)

    private fun MockRequestHandleScope.json(texto: String, estado: HttpStatusCode = HttpStatusCode.OK) =
        respond(texto, estado, headersOf(HttpHeaders.ContentType, "application/json"))

    private fun login(debeCambiar: Boolean) =
        """{"token":"T1","caducaEn":"2027-01-18T20:00:00+01:00","debeCambiarContrasena":$debeCambiar,"usuario":$usuario}"""

    @Test
    fun entrarGuardaElTokenYAbre() = runTest {
        val memoria = Memoria()
        var enviado = ""
        val s = sesion(memoria) { enviado = it.body.toByteArray().decodeToString(); json(login(false)) }

        s.entrar("10003", "clave")

        assertEquals("""{"nip":"10003","contrasena":"clave","dispositivo":"android"}""", enviado)
        assertEquals("T1", memoria.token)
        assertEquals("Grupo 1", assertIs<EstadoSesion.Dentro>(s.estado.value).usuario.grupo?.nombre)
    }

    @Test
    fun credencialesMalasNoSonUnaSesionCaducada() = runTest {
        val s = sesion {
            json("""{"codigo":"CREDENCIALES_INVALIDAS","mensaje":"No"}""", HttpStatusCode.Unauthorized)
        }
        val error = assertFailsWith<ErrorApi> { s.entrar("10003", "mal") }
        assertEquals("CREDENCIALES_INVALIDAS", error.codigo)
        assertEquals(EstadoSesion.Fuera(aviso = null), s.estado.value)
    }

    @Test
    fun primerAccesoObligaACambiarLaContrasena() = runTest {
        val s = sesion {
            if (it.url.encodedPath == "/api/auth/login") {
                json(login(true))
            } else {
                assertEquals("Bearer T1", it.headers[HttpHeaders.Authorization])
                respond("", HttpStatusCode.NoContent)
            }
        }
        s.entrar("10042", "clave")
        assertIs<EstadoSesion.CambiarContrasena>(s.estado.value)
        s.cambiarContrasena("clave", "otra-mas-larga")
        assertIs<EstadoSesion.Dentro>(s.estado.value)
    }

    @Test
    fun tokenCaducadoVuelveAlAccesoYLoBorra() = runTest {
        val memoria = Memoria("viejo")
        val s = sesion(memoria) {
            json("""{"codigo":"NO_AUTENTICADO","mensaje":"No"}""", HttpStatusCode.Unauthorized)
        }
        assertEquals(EstadoSesion.Comprobando, s.estado.value)
        s.recuperar()
        assertIs<EstadoSesion.Fuera>(s.estado.value)
        assertNull(memoria.token)
    }

    @Test
    fun sinConexionConservaElTokenYDejaReintentar() = runTest {
        val memoria = Memoria("bueno")
        var hayRed = false
        val s = sesion(memoria) {
            if (!hayRed) throw IOException("sin red")
            json("""{"debeCambiarContrasena":false,"usuario":$usuario}""")
        }
        s.recuperar()
        assertIs<EstadoSesion.SinComprobar>(s.estado.value)
        assertEquals("bueno", memoria.token)
        hayRed = true
        s.recuperar()
        assertIs<EstadoSesion.Dentro>(s.estado.value)
    }

    @Test
    fun entrarSinConexion() = runTest {
        val s = sesion { throw IOException("sin red") }
        assertFailsWith<SinConexion> { s.entrar("10003", "clave") }
    }

    @Test
    fun salirCierraAunqueElServidorNoConteste() = runTest {
        val memoria = Memoria()
        val s = sesion(memoria) {
            if (it.url.encodedPath == "/api/auth/login") json(login(false)) else throw IOException("sin red")
        }
        s.entrar("10003", "clave")
        s.salir()
        assertEquals(EstadoSesion.Fuera(), s.estado.value)
        assertNull(memoria.token)
    }
}
