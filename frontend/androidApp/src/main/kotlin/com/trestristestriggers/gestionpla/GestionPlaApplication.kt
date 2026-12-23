package com.trestristestriggers.gestionpla

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.sesion.AlmacenToken
import com.trestristestriggers.gestionpla.sesion.Dispositivo
import com.trestristestriggers.gestionpla.sesion.Sesion

// 10.0.2.2 es, dentro del emulador, el ordenador donde corre el back
private const val SERVIDOR = "http://10.0.2.2:8080"

/** Vive mientras la aplicación está abierta: por eso la sesión está aquí y no en MainActivity. */
class GestionPlaApplication : Application() {
    val sesion by lazy { Sesion(ClienteApi(SERVIDOR), Dispositivo.ANDROID, AlmacenAndroid(this)) }
}

/** Preferencias privadas: las demás aplicaciones no pueden leerlas. */
private class AlmacenAndroid(contexto: Context) : AlmacenToken {
    private val preferencias = contexto.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    override fun leer(): String? = preferencias.getString("token", null)

    override fun guardar(token: String?) = preferencias.edit { putString("token", token) }
}