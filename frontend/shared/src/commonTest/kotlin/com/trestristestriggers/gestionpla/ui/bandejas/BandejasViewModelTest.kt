package com.trestristestriggers.gestionpla.ui.bandejas

import com.trestristestriggers.gestionpla.bandejas.PeticionPublicacion
import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.sesion.Rango
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

@OptIn(ExperimentalCoroutinesApi::class)
class BandejasViewModelTest {

    private val pedidas = mutableListOf<String>()
    private var enviado = ""

    private fun resumen(id: Int, titulo: String) = """{"id":$id,"titulo":"$titulo",
        "autor":{"nip":"90003","rango":"inspector"},"publicadaEn":"2026-12-21T09:30:00+01:00",
        "etiqueta":null,"tieneAdjuntos":false}"""

    private val vm = BandejasViewModel(ClienteApi("http://prueba", MockEngine { peticion ->
        val ruta = peticion.url.encodedPathAndQuery
        pedidas += ruta
        if (ruta.endsWith("etiquetaId=3")) delay(300)
        val (estado, cuerpo) = when {
            ruta == "/api/etiquetas" -> HttpStatusCode.OK to """[{"id":3,"nombre":"Avisos"},{"id":2,"nombre":"Formación"}]"""
            ruta == "/api/publicaciones/1" -> HttpStatusCode.OK to """{"id":1,"titulo":"Uno",
                "autor":{"nip":"90003","rango":"inspector"},"publicadaEn":"2026-12-21T09:30:00+01:00",
                "etiqueta":{"id":3,"nombre":"Avisos"},"texto":"Hola","grupos":[{"id":5,"nombre":"Grupo 1"}],"adjuntos":[]}"""
            ruta == "/api/publicaciones/99" ->
                HttpStatusCode.NotFound to """{"codigo":"NO_ENCONTRADO","mensaje":"No existe"}"""
            ruta == "/api/grupos" -> HttpStatusCode.OK to """[{"id":5,"nombre":"Grupo 1","esAdministracion":false,
                "activo":true,"miembros":7},{"id":6,"nombre":"Antiguo","esAdministracion":false,"activo":false,"miembros":0}]"""
            peticion.method == HttpMethod.Post -> {
                enviado = peticion.body.toByteArray().decodeToString()
                if ("inactivo" in enviado) HttpStatusCode.Conflict to """{"codigo":"GRUPO_INACTIVO","mensaje":"Ese grupo no está activo"}"""
                else HttpStatusCode.Created to """{"id":2,"titulo":"Nueva","autor":{"nip":"10003","rango":"agente"},
                    "publicadaEn":"2026-12-23T09:30:00+01:00","etiqueta":null,"texto":"Hola","grupos":[],"adjuntos":[]}"""
            }
            else -> HttpStatusCode.OK to """{"contenido":[${resumen(1, ruta.substringAfter('?'))}],"pagina":0,"totalPaginas":2}"""
        }
        respond(cuerpo, estado, headersOf(HttpHeaders.ContentType, "application/json"))
    }))

    @BeforeTest fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun limpiar() = Dispatchers.resetMain()

    private suspend fun esperar() = withContext(Dispatchers.Default) {
        withTimeout(5_000) { while (vm.cargando) delay(10) }
    }

    @Test
    fun cargaLaListaYLasEtiquetas() = runTest {
        vm.cargar(); esperar()
        assertEquals(listOf("Avisos", "Formación"), vm.etiquetas.map { it.nombre })
        assertEquals(Rango.INSPECTOR, vm.publicaciones.single().autor.rango)
        assertEquals(2, vm.totalPaginas)
    }

    @Test
    fun filtrarVuelveALaPrimeraPagina() = runTest {
        vm.irAPagina(1); esperar()
        vm.filtrar(2); esperar()
        assertEquals("/api/publicaciones?pagina=0&etiquetaId=2", pedidas.last())
        assertEquals(1, pedidas.count { it == "/api/etiquetas" })
    }

    @Test
    fun siSeCambiaDeFiltroSoloCuentaElUltimo() = runTest {
        vm.cargar(); esperar()
        vm.filtrar(3)
        withContext(Dispatchers.Default) { delay(100) }
        vm.filtrar(2); esperar()
        withContext(Dispatchers.Default) { delay(400) }
        assertEquals("pagina=0&etiquetaId=2", vm.publicaciones.single().titulo)
    }

    @Test
    fun abrirYVolver() = runTest {
        vm.abrir(1); esperar()
        assertEquals("Grupo 1", vm.abierta?.grupos?.single()?.nombre)
        vm.volver()
        assertNull(vm.abierta)
    }

    @Test
    fun abrirUnaQueNoExisteAvisa() = runTest {
        vm.abrir(99); esperar()
        assertEquals("No existe", vm.error)
        assertNull(vm.abierta)
    }

    @Test
    fun publicarVuelveALaListaSinFiltro() = runTest {
        vm.irAPagina(1); esperar()
        vm.filtrar(2); esperar()
        vm.nueva(); esperar()
        assertEquals(listOf("Grupo 1"), vm.grupos.map { it.nombre })
        assertTrue(vm.escribiendo)

        vm.publicar(PeticionPublicacion("Nueva", "Hola", null, listOf(5))); esperar()

        assertEquals("""{"titulo":"Nueva","texto":"Hola","etiquetaId":null,"grupoIds":[5]}""", enviado)
        assertFalse(vm.escribiendo)
        assertEquals("/api/publicaciones?pagina=0", pedidas.last())
        assertEquals("pagina=0", vm.publicaciones.single().titulo)
    }

    @Test
    fun siFallaAlPublicarSigueElFormulario() = runTest {
        vm.nueva(); esperar()
        vm.publicar(PeticionPublicacion("inactivo", "Hola", null, listOf(6))); esperar()
        assertTrue(vm.escribiendo)
        assertEquals("Ese grupo no está activo", vm.error)
        vm.cancelar()
        assertFalse(vm.escribiendo)
        assertNull(vm.error)
    }
}
