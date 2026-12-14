package com.trestristestriggers.gestionpla.ui.navegacion

import gestionpla.shared.generated.resources.Res
import gestionpla.shared.generated.resources.ic_calendario
import gestionpla.shared.generated.resources.ic_casa
import gestionpla.shared.generated.resources.ic_novedades
import org.jetbrains.compose.resources.DrawableResource

// texto: descripción del botón (accesibilidad); titulo: lo que muestra la barra superior
enum class OpcionBarra(val texto: String, val titulo: String, val icono: DrawableResource) {
    INICIO("Inicio", "Inicio", Res.drawable.ic_casa),
    CALENDARIO("Calendario", "Horario mensual", Res.drawable.ic_calendario),
    NOVEDADES("Novedades", "Novedades", Res.drawable.ic_novedades)
}
