package com.trestristestriggers.gestionpla.sesion

import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.red.FalloApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

sealed interface EstadoSesion {
    data object Comprobando : EstadoSesion

    data class SinComprobar(val mensaje: String) : EstadoSesion
    data class Fuera(val aviso: String? = null) : EstadoSesion
    data class CambiarContrasena(val usuario: Usuario) : EstadoSesion
    data class Dentro(val usuario: Usuario) : EstadoSesion
}

interface AlmacenToken {
    fun leer(): String?
    fun guardar(token: String?)
}

private object SinAlmacen : AlmacenToken {
    override fun leer(): String? = null
    override fun guardar(token: String?) = Unit
}

class Sesion(
    private val api: ClienteApi,
    private val dispositivo: Dispositivo,
    private val almacen: AlmacenToken = SinAlmacen
) {
    private val _estado = MutableStateFlow<EstadoSesion>(EstadoSesion.Fuera())
    val estado: StateFlow<EstadoSesion> = _estado.asStateFlow()

    init {
        api.token = almacen.leer()
        if (api.token != null) _estado.value = EstadoSesion.Comprobando
        api.alCaducar = {
            cerrar("Tu sesión ha caducado. Vuelve a entrar")
        }
    }

    suspend fun recuperar() {
        if (api.token == null) return
        _estado.value = EstadoSesion.Comprobando
        try {
            val yo: RespuestaYo = api.get("/api/auth/yo")
            abrir(yo.usuario, yo.debeCambiarContrasena)
        } catch (e: FalloApi) {
            if (api.token != null) _estado.value = EstadoSesion.SinComprobar(e.message.orEmpty())
        }
    }

    suspend fun entrar(nip: String, contrasena: String) {
        val r: RespuestaLogin = api.post("/api/auth/login", PeticionLogin(nip, contrasena, dispositivo))
        api.token = r.token
        almacen.guardar(r.token)
        abrir(r.usuario, r.debeCambiarContrasena)
    }

    suspend fun cambiarContrasena(actual: String, nueva: String) {
        api.post<PeticionContrasena, Unit>("/api/auth/contrasena", PeticionContrasena(actual, nueva))
        val antes = _estado.value
        if (antes is EstadoSesion.CambiarContrasena) _estado.value = EstadoSesion.Dentro(antes.usuario)
    }

    suspend fun salir() = withContext(NonCancellable) {
        if (api.token == null) return@withContext
        try {
            withTimeoutOrNull(3.seconds) { api.post<Unit>("/api/auth/logout") }
        } catch (e: FalloApi) {}
        cerrar(aviso = null)
    }

    private fun abrir(usuario: Usuario, debeCambiar: Boolean) {
        _estado.value =
            if (debeCambiar) EstadoSesion.CambiarContrasena(usuario) else EstadoSesion.Dentro(usuario)
    }

    private fun cerrar(aviso: String?) {
        api.token = null
        almacen.guardar(null)
        _estado.value = EstadoSesion.Fuera(aviso)
    }
}

