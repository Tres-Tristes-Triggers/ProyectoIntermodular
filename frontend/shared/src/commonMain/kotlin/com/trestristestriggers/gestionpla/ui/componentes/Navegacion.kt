package com.trestristestriggers.gestionpla.ui.componentes

import androidx.compose.runtime.Immutable

@Immutable
data class ElementoNavegacion(
    val clave: String,
    val etiqueta: String,
    val icono: PlIcono,
    val atajo: String? = null,
)

object Navegacion {
    val inicio = ElementoNavegacion("inicio", "Inicio", PlIcono.Inicio, "Ctrl+1")

    val bandejas = ElementoNavegacion("bandejas", "Bandejas", PlIcono.Novedades, "Ctrl+2")
    val calendario = ElementoNavegacion("calendario", "Calendario", PlIcono.Calendario, "Ctrl+3")
    val horario = ElementoNavegacion("horario", "Horario y fichajes", PlIcono.Reloj, "Ctrl+4")
    val solicitudes = ElementoNavegacion("solicitudes", "Solicitudes", PlIcono.Carta, "Ctrl+5")
    val grupos = ElementoNavegacion("grupos", "Grupos", PlIcono.Equipo, "Ctrl+6")
    val crearAgente =
        ElementoNavegacion("crear-agente", "Crear agente", PlIcono.AnadirUsuario, "Ctrl+7")
    val ajustes = ElementoNavegacion("ajustes", "Ajustes", PlIcono.Ajustes, "Ctrl+8")

    val web = listOf(inicio, bandejas, calendario, horario, solicitudes, grupos, crearAgente)
    val escritorio = web + ajustes

    val movilMenu = listOf(inicio, calendario, horario, solicitudes, grupos, crearAgente, ajustes)

    val movilInferior = listOf(inicio, calendario, solicitudes)
}
