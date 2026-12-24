package com.trestristestriggers.gestionpla.ui.navegacion

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.sesion.Dispositivo
import com.trestristestriggers.gestionpla.sesion.Grupo
import com.trestristestriggers.gestionpla.sesion.Rango
import com.trestristestriggers.gestionpla.sesion.Usuario
import com.trestristestriggers.gestionpla.ui.bandejas.PantallaBandejas
import com.trestristestriggers.gestionpla.ui.calendario.PantallaCalendario
import com.trestristestriggers.gestionpla.ui.componentes.MovilMenuLateral
import com.trestristestriggers.gestionpla.ui.inicio.InicioRuta
import com.trestristestriggers.gestionpla.ui.perfil.PerfilRuta
import com.trestristestriggers.gestionpla.ui.solicitudes.PantallaSolicitudes
import com.trestristestriggers.gestionpla.ui.tema.AzulNavegacion
import com.trestristestriggers.gestionpla.ui.tema.AzulPrimario
import com.trestristestriggers.gestionpla.ui.tema.Blanco
import com.trestristestriggers.gestionpla.ui.tema.DoradoAcento
import com.trestristestriggers.gestionpla.ui.tema.TemaGestionPla
import gestionpla.shared.generated.resources.Res
import gestionpla.shared.generated.resources.ic_menu
import gestionpla.shared.generated.resources.logo_pla
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun PantallaBase(usuario: Usuario, dispositivo: Dispositivo, cliente: ClienteApi ,onCerrarSesion: () -> Unit) {
    val opciones = OpcionBarra.de(usuario.rango, dispositivo)
    var seleccionada by rememberSaveable { mutableStateOf(opciones.first()) }
    val menu = rememberDrawerState(DrawerValue.Closed)
    val alcance = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = menu,
        drawerContent = {
            MovilMenuLateral(
                nombre = "${usuario.nombre} ${usuario.apellidos}",
                rol = listOfNotNull(
                    usuario.funcion?.texto ?: usuario.rango.texto,
                    usuario.grupo?.nombre
                ).joinToString(" · "),
                seleccionado = seleccionada.menu.clave,
                onSeleccionar = { elemento ->
                    seleccionada = opciones.first { it.menu == elemento }
                    alcance.launch { menu.close() }
                },
                onCerrarSesion = onCerrarSesion,
                modifier = Modifier.background(AzulNavegacion).systemBarsPadding(),
                elementos = opciones.map { it.menu }
            )
        }
    ) {
        Scaffold(
            topBar = {
                BarraSuperior(
                    titulo = seleccionada.titulo,
                    onMenu = { alcance.launch { menu.open() } })
            },
            bottomBar = {
                BarraInferior(
                    opciones = opciones,
                    seleccionada = seleccionada,
                    onSeleccionar = { opcion -> seleccionada = opcion }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            ContenidoPantalla(
                opcion = seleccionada,
                cliente = cliente,
                usuarioId = usuario.id,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

// Cada pantalla nueva se engancha aquí con una línea
@Composable
fun ContenidoPantalla(opcion: OpcionBarra, cliente: ClienteApi, usuarioId: Long, modifier: Modifier = Modifier) {
    var mostrandoPerfil by rememberSaveable(usuarioId) {mutableStateOf(false)}

    when (opcion) {
        OpcionBarra.INICIO -> {
            if (mostrandoPerfil){
                PerfilRuta(
                    cliente = cliente,
                    usuarioId = usuarioId,
                    modifier = modifier,
                    onVolver = { mostrandoPerfil = false }
                )
            }else{
                InicioRuta(
                    cliente = cliente,
                    usuarioId = usuarioId,
                    modifier = modifier,
                    onVerPerfil = { mostrandoPerfil = true }
                )
            }
        }
        OpcionBarra.SOLICITUDES -> PantallaSolicitudes(modifier)
        OpcionBarra.CALENDARIO -> PantallaCalendario(modifier)
        OpcionBarra.BANDEJAS -> PantallaBandejas(modifier)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(titulo: String, onMenu: () -> Unit) {
    // Sin altura fija: la barra crece para dejar sitio a la barra de estado del móvil
    Column {
        CenterAlignedTopAppBar(
            title = { Text(titulo) },
            navigationIcon = {
                IconButton(
                    onClick = onMenu,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_menu),
                        contentDescription = "Menú",
                        modifier = Modifier.size(40.dp)
                    )
                }
            },
            actions = {
                Image(
                    painter = painterResource(Res.drawable.logo_pla),
                    contentDescription = "Logo PLA",
                    modifier = Modifier.padding(end = 8.dp).size(44.dp)
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = AzulNavegacion,
                titleContentColor = Blanco,
                navigationIconContentColor = Blanco,
                actionIconContentColor = Blanco
            )
        )
        LineaDorada()
    }
}

@Composable
fun BarraInferior(
    opciones: List<OpcionBarra>,
    seleccionada: OpcionBarra,
    onSeleccionar: (OpcionBarra) -> Unit
) {
    Column(modifier = Modifier.background(AzulNavegacion)) {
        LineaDorada()
        Row(modifier = Modifier.fillMaxWidth()) {
            opciones.forEach { opcion ->
                BotonBarra(
                    opcion = opcion,
                    seleccionado = opcion == seleccionada,
                    onClick = { onSeleccionar(opcion) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// Toda la caja es el botón: el seleccionado se pinta entero con el azul primario
@Composable
fun BotonBarra(
    opcion: OpcionBarra,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // La barra de gestos es fina y puede quedar dentro del botón, así el icono se ve centrado.
    // Los tres botones de Android son más altos: ahí sí hay que dejarles su hueco debajo
    val margenSistema = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val margenInferior = if (margenSistema > 32.dp) margenSistema else 0.dp

    Box(
        // El padding va después del fondo para que el color llegue hasta el borde inferior
        modifier = modifier
            .background(if (seleccionado) AzulPrimario else Color.Transparent)
            .selectable(selected = seleccionado, onClick = onClick, role = Role.Tab)
            .height(72.dp + margenInferior)
            .padding(bottom = margenInferior),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(opcion.icono),
            contentDescription = opcion.texto,
            tint = Blanco,
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
fun LineaDorada() {
    Box(modifier = Modifier.fillMaxWidth().height(5.dp).background(DoradoAcento))
}

@Preview
@Composable
fun PantallaBasePreview() {
    TemaGestionPla {
        PantallaBase(
            usuario = Usuario(1, "10003", "Pablo", "Ejemplo Ficticio", Rango.AGENTE, grupo = Grupo(1, "Grupo 1")),
            cliente = ClienteApi("http://localhost:8080"),
            dispositivo = Dispositivo.ANDROID,
            onCerrarSesion = {}
        )
    }
}

@Preview
@Composable
fun BarraSuperiorPreview() {
    TemaGestionPla {
        BarraSuperior(titulo = "Inicio", onMenu = {})
    }
}

@Preview
@Composable
fun BarraInferiorPreview() {
    TemaGestionPla {
        BarraInferior(
            opciones = OpcionBarra.de(Rango.AGENTE, Dispositivo.ANDROID),
            seleccionada = OpcionBarra.SOLICITUDES,
            onSeleccionar = {}
        )
    }
}
