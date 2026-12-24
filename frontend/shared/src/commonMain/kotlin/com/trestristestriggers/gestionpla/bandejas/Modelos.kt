package com.trestristestriggers.gestionpla.bandejas

import com.trestristestriggers.gestionpla.sesion.Grupo
import com.trestristestriggers.gestionpla.sesion.Rango
import kotlinx.serialization.Serializable

@Serializable
data class Etiqueta(val id: Long, val nombre: String)

@Serializable
data class Autor(val nip: String, val rango: Rango)

@Serializable
data class Adjunto(val id: Long, val nombre: String, val tipoMime: String)

@Serializable
data class PublicacionResumen(
    val id: Long,
    val titulo: String,
    val autor: Autor,
    val publicadaEn: String,
    val etiqueta: Etiqueta? = null,
    val tieneAdjuntos: Boolean,
)

@Serializable
data class PublicacionDetalle(
    val id: Long,
    val titulo: String,
    val autor: Autor,
    val publicadaEn: String,
    val etiqueta: Etiqueta? = null,
    val texto: String,
    val grupos: List<Grupo>,
    val adjuntos: List<Adjunto>,
)

@Serializable
data class PaginaPublicaciones(
    val contenido: List<PublicacionResumen>,
    val pagina: Int,
    val totalPaginas: Int,
)

@Serializable
data class GrupoDestino(val id: Long, val nombre: String, val activo: Boolean)

@Serializable
data class PeticionPublicacion(
    val titulo: String,
    val texto: String,
    val etiquetaId: Long?,
    val grupoIds: List<Long>,
)