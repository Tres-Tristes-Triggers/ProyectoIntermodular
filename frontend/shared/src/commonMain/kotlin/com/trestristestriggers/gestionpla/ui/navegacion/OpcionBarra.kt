package com.trestristestriggers.gestionpla.ui.navegacion

import com.trestristestriggers.gestionpla.sesion.Dispositivo
import com.trestristestriggers.gestionpla.sesion.Rango
import com.trestristestriggers.gestionpla.ui.componentes.ElementoNavegacion
import com.trestristestriggers.gestionpla.ui.componentes.Navegacion
import gestionpla.shared.generated.resources.Res
import gestionpla.shared.generated.resources.ic_calendario
import gestionpla.shared.generated.resources.ic_carta
import gestionpla.shared.generated.resources.ic_casa
import gestionpla.shared.generated.resources.ic_novedades
import org.jetbrains.compose.resources.DrawableResource

// texto: descripción del botón (accesibilidad); titulo: lo que muestra la barra superior
enum class OpcionBarra(
    val texto: String,
    val titulo: String,
    val icono: DrawableResource,
    val menu: ElementoNavegacion,
) {
    INICIO("Inicio", "Inicio", Res.drawable.ic_casa, Navegacion.inicio),
    CALENDARIO("Calendario", "Horario mensual", Res.drawable.ic_calendario, Navegacion.calendario),
    SOLICITUDES("Solicitudes", "Solicitudes", Res.drawable.ic_carta, Navegacion.solicitudes),

    BANDEJAS("Bandejas", "Bandejas", Res.drawable.ic_novedades, Navegacion.bandejas);

    companion object {
        /** Lo que puede abrir cada persona; la primera es donde entra. Las bandejas son solo de escritorio. */
        fun de(rango: Rango, dispositivo: Dispositivo): List<OpcionBarra> = when {
            rango == Rango.JEFATURA -> listOf(BANDEJAS)
            dispositivo == Dispositivo.ESCRITORIO -> listOf(INICIO, BANDEJAS, CALENDARIO, SOLICITUDES)
            else -> listOf(INICIO, CALENDARIO, SOLICITUDES)
        }
    }
}
