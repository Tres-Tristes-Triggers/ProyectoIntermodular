package com.trestristestriggers.gestionpla.ui.inicio

import com.trestristestriggers.gestionpla.sesion.Grupo
import com.trestristestriggers.gestionpla.sesion.Usuario
import kotlinx.serialization.Serializable

@Serializable
data class TurnoInicio(
    val id: Long,
    val nombre: String,
    val horaInicio: String,
    val horaFin: String,
)

@Serializable
data class JornadaInicio(
    val id: Long,
    val fecha: String,
    val turno: TurnoInicio,
    val grupo: Grupo,
    val origen: String
)

@Serializable
data class RespuestaInicio(
    val usuario: Usuario,
    val grupo: Grupo?,
    val jornadaActual: JornadaInicio?,
    val proximaJornada: JornadaInicio?,
    val companeros: List<Usuario>,
)