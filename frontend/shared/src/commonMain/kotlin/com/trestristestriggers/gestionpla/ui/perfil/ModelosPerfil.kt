package com.trestristestriggers.gestionpla.ui.perfil

import com.trestristestriggers.gestionpla.sesion.Funcion
import com.trestristestriggers.gestionpla.sesion.Grupo
import com.trestristestriggers.gestionpla.sesion.Rango
import kotlinx.serialization.Serializable

@Serializable
data class FichaPerfil(
    val id: Long,
    val nip: String,
    val nombre: String,
    val apellidos: String,
    val rango: Rango,
    val funcion: Funcion?,
    val grupo: Grupo?,
    val tieneFoto: Boolean,
    val correo: String?,
)