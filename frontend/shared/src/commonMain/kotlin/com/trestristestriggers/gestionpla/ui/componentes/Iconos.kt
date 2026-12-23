package com.trestristestriggers.gestionpla.ui.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.ui.tema.PlTema
import com.trestristestriggers.gestionpla.ui.tema.Rotulo
import com.trestristestriggers.gestionpla.ui.tema.VistaPrevia
import gestionpla.shared.generated.resources.Res
import gestionpla.shared.generated.resources.escudo
import gestionpla.shared.generated.resources.ic_ajustes
import gestionpla.shared.generated.resources.ic_anadir_usuario
import gestionpla.shared.generated.resources.ic_buscar
import gestionpla.shared.generated.resources.ic_calendario
import gestionpla.shared.generated.resources.ic_cambiar_usuario
import gestionpla.shared.generated.resources.ic_campana
import gestionpla.shared.generated.resources.ic_carta
import gestionpla.shared.generated.resources.ic_cerrar
import gestionpla.shared.generated.resources.ic_cerrar_sesion
import gestionpla.shared.generated.resources.ic_check
import gestionpla.shared.generated.resources.ic_chevron_abajo
import gestionpla.shared.generated.resources.ic_chevron_derecha
import gestionpla.shared.generated.resources.ic_chevron_izquierda
import gestionpla.shared.generated.resources.ic_eliminar_usuario
import gestionpla.shared.generated.resources.ic_equipo
import gestionpla.shared.generated.resources.ic_formulario
import gestionpla.shared.generated.resources.ic_inicio
import gestionpla.shared.generated.resources.ic_intercambio
import gestionpla.shared.generated.resources.ic_llave
import gestionpla.shared.generated.resources.ic_mas
import gestionpla.shared.generated.resources.ic_mas_opciones
import gestionpla.shared.generated.resources.ic_maximizar
import gestionpla.shared.generated.resources.ic_menu
import gestionpla.shared.generated.resources.ic_minimizar
import gestionpla.shared.generated.resources.ic_novedades
import gestionpla.shared.generated.resources.ic_ojo
import gestionpla.shared.generated.resources.ic_ojo_tachado
import gestionpla.shared.generated.resources.ic_playa
import gestionpla.shared.generated.resources.ic_reloj
import gestionpla.shared.generated.resources.ic_usuario
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

enum class PlIcono(val recurso: DrawableResource) {
    Inicio(Res.drawable.ic_inicio),
    Novedades(Res.drawable.ic_novedades),
    Calendario(Res.drawable.ic_calendario),
    Reloj(Res.drawable.ic_reloj),
    Carta(Res.drawable.ic_carta),
    Equipo(Res.drawable.ic_equipo),
    Ajustes(Res.drawable.ic_ajustes),
    CerrarSesion(Res.drawable.ic_cerrar_sesion),
    AnadirUsuario(Res.drawable.ic_anadir_usuario),
    Playa(Res.drawable.ic_playa),
    Formulario(Res.drawable.ic_formulario),
    Intercambio(Res.drawable.ic_intercambio),
    Menu(Res.drawable.ic_menu),
    ChevronDerecha(Res.drawable.ic_chevron_derecha),
    ChevronIzquierda(Res.drawable.ic_chevron_izquierda),
    ChevronAbajo(Res.drawable.ic_chevron_abajo),
    MasOpciones(Res.drawable.ic_mas_opciones),
    Buscar(Res.drawable.ic_buscar),
    Campana(Res.drawable.ic_campana),
    Usuario(Res.drawable.ic_usuario),
    Llave(Res.drawable.ic_llave),
    Ojo(Res.drawable.ic_ojo),
    OjoTachado(Res.drawable.ic_ojo_tachado),
    Check(Res.drawable.ic_check),
    Mas(Res.drawable.ic_mas),
    Cerrar(Res.drawable.ic_cerrar),
    Minimizar(Res.drawable.ic_minimizar),
    Maximizar(Res.drawable.ic_maximizar),
    EliminarUsuario(Res.drawable.ic_eliminar_usuario),
    CambiarUsuario(Res.drawable.ic_cambiar_usuario),
}

@Composable
fun Icono(
    icono: PlIcono,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tamano: Dp = 24.dp,
    tinte: Color = PlTema.colores.iconDefault,
) {
    Image(
        painter = painterResource(icono.recurso),
        contentDescription = contentDescription,
        modifier = modifier.size(tamano),
        colorFilter = if (tinte == Color.Unspecified) null else ColorFilter.tint(tinte),
    )
}

@Composable
fun Escudo(modifier: Modifier = Modifier, tamano: Dp = 44.dp) {
    Image(
        painter = painterResource(Res.drawable.escudo),
        contentDescription = "Escudo de la Policía Local de Almassora",
        modifier = modifier.size(tamano),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun MuestrasIconos() {
    Rotulo("Escudo")
    Escudo()
    Rotulo("Iconos (tinte iconDefault)")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PlIcono.entries.forEach { icono ->
            Column(Modifier.width(84.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icono(icono, contentDescription = icono.name)
                Rotulo(icono.name)
            }
        }
    }
    Rotulo("Tinte iconActive")
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(PlIcono.Inicio, PlIcono.Calendario, PlIcono.Carta).forEach {
            Icono(it, contentDescription = it.name, tinte = PlTema.colores.iconActive)
        }
    }
}

@Preview(name = "Día", group = "Iconos", widthDp = 440)
@Composable
private fun IconosDiaPreview() = VistaPrevia { MuestrasIconos() }

@Preview(name = "Noche", group = "Iconos", widthDp = 440)
@Composable
private fun IconosNochePreview() = VistaPrevia(modoNoche = true) { MuestrasIconos() }
