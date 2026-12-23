package com.trestristestriggers.gestionpla.sesion

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Dispositivo {
    @SerialName("escritorio") ESCRITORIO,
    @SerialName("android") ANDROID
}

@Serializable
enum class Rango(val texto: String) {
    @SerialName("agente") AGENTE("Agente"),
    @SerialName("inspector") INSPECTOR("Inspector"),
    @SerialName("intendente") INTENDENTE("Intendente"),
    @SerialName("jefatura") JEFATURA("Jefatura")
}

@Serializable
enum class Funcion(val texto: String) {
    @SerialName("oficial") OFICIAL("Oficial"),
    @SerialName("suboficial") SUBOFICIAL("Suboficial")
}

@Serializable
data class Grupo(val id: Long, val nombre: String)

@Serializable
data class Usuario(
    val id: Long,
    val nip: String,
    val nombre: String,
    val apellidos: String,
    val rango: Rango,
    val funcion: Funcion? = null,
    val grupo: Grupo? = null,
)

@Serializable
data class PeticionLogin(val nip: String, val contrasena: String, val dispositivo: Dispositivo)

@Serializable
data class RespuestaLogin(val token: String, val debeCambiarContrasena: Boolean, val usuario: Usuario)

@Serializable
data class RespuestaYo(val debeCambiarContrasena: Boolean, val usuario: Usuario)

@Serializable
data class PeticionContrasena(val contrasenaActual: String, val contrasenaNueva: String)