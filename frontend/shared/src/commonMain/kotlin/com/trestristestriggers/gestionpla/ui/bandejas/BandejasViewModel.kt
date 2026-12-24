package com.trestristestriggers.gestionpla.ui.bandejas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trestristestriggers.gestionpla.bandejas.*
import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.red.FalloApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class BandejasViewModel(private val api: ClienteApi) : ViewModel() {
    var etiquetas by mutableStateOf<List<Etiqueta>>(emptyList())
        private set
    var etiquetaId by mutableStateOf<Long?>(null)
        private set
    var publicaciones by mutableStateOf<List<PublicacionResumen>>(emptyList())
        private set
    var pagina by mutableStateOf(0)
        private set
    var totalPaginas by mutableStateOf(0)
        private set
    var abierta by mutableStateOf<PublicacionDetalle?>(null)
        private set
    var grupos by mutableStateOf<List<GrupoDestino>>(emptyList())
        private set
    var escribiendo by mutableStateOf(false)
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var tarea: Job? = null

    fun cargar() = pedir { listar() }

    private suspend fun listar() {
        if (etiquetas.isEmpty()) etiquetas = api.get("/api/etiquetas")
        val filtro = etiquetaId?.let { "&etiquetaId=$it" }.orEmpty()
        val respuesta: PaginaPublicaciones = api.get("/api/publicaciones?pagina=$pagina$filtro")
        publicaciones = respuesta.contenido
        totalPaginas = respuesta.totalPaginas
    }

    fun filtrar(id: Long?) {
        etiquetaId = id
        pagina = 0
        cargar()
    }

    fun irAPagina(numero: Int) {
        pagina = numero
        cargar()
    }

    fun abrir(id: Long) = pedir {
        abierta = api.get("/api/publicaciones/$id")
    }

    fun volver() {
        abierta = null
    }

    fun nueva() = pedir {
        grupos = api.get<List<GrupoDestino>>("/api/grupos").filter { it.activo }
        escribiendo = true
    }

    fun cancelar() {
        escribiendo = false
        error = null
    }

    fun publicar(peticion: PeticionPublicacion) = pedir {
        api.post<PeticionPublicacion, PublicacionDetalle>("/api/publicaciones", peticion)
        escribiendo = false
        // Vuelve al principio y sin filtro, para que se vea la que se acaba de publicar
        etiquetaId = null
        pagina = 0
        listar()
    }

    private fun pedir(accion: suspend () -> Unit) {
        // Si se pulsa otra cosa antes de que conteste, solo cuenta la última
        tarea?.cancel()
        cargando = true
        error = null
        tarea = viewModelScope.launch {
            try {
                accion()
            } catch (e: FalloApi) {
                error = e.message
            }
            cargando = false
        }
    }
}