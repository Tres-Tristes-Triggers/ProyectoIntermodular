package com.trestristestriggers.gestionpla.ui.bandejas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.trestristestriggers.gestionpla.bandejas.Etiqueta
import com.trestristestriggers.gestionpla.bandejas.GrupoDestino
import com.trestristestriggers.gestionpla.bandejas.PeticionPublicacion
import com.trestristestriggers.gestionpla.ui.acceso.ErrorAcceso
import com.trestristestriggers.gestionpla.ui.componentes.Boton
import com.trestristestriggers.gestionpla.ui.componentes.Campo
import com.trestristestriggers.gestionpla.ui.componentes.DialogoConfirmacion
import com.trestristestriggers.gestionpla.ui.componentes.TamanoBoton
import com.trestristestriggers.gestionpla.ui.componentes.TipoBoton
import com.trestristestriggers.gestionpla.ui.tema.PlTema

@Composable
fun FormularioPublicacion(
    etiquetas: List<Etiqueta>,
    grupos: List<GrupoDestino>,
    enviando: Boolean,
    error: String?,
    onCancelar: () -> Unit,
    onPublicar: (PeticionPublicacion) -> Unit,
    modifier: Modifier = Modifier,
) {
    var titulo by rememberSaveable { mutableStateOf("") }
    var texto by rememberSaveable { mutableStateOf("") }
    var etiquetaId by rememberSaveable { mutableStateOf<Long?>(null) }
    // Sin ningún grupo elegido, es para todos
    var grupoIds by rememberSaveable { mutableStateOf(listOf<Long>()) }
    var confirmando by rememberSaveable { mutableStateOf(false) }
    val ancho = Modifier.widthIn(max = 800.dp).fillMaxWidth()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            "Nueva publicación",
            style = PlTema.tipografia.tituloSeccion,
            color = PlTema.colores.textPrimary,
        )
        Campo("Título", titulo, { titulo = it }, ancho)
        Campo("Texto", texto, { texto = it }, ancho, lineas = 8)
        Opciones("Etiqueta") {
            BotonFiltro("Sin etiqueta", etiquetaId == null) { etiquetaId = null }
            etiquetas.forEach { etiqueta ->
                BotonFiltro(etiqueta.nombre, etiquetaId == etiqueta.id) { etiquetaId = etiqueta.id }
            }
        }
        Opciones("Para quién") {
            BotonFiltro("Todos", grupoIds.isEmpty()) { grupoIds = emptyList() }
            grupos.forEach { grupo ->
                val elegido = grupo.id in grupoIds
                BotonFiltro(grupo.nombre, elegido) {
                    grupoIds = if (elegido) grupoIds - grupo.id else grupoIds + grupo.id
                }
            }
        }
        if (error != null) ErrorAcceso(error)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Boton(
                texto = "Cancelar",
                onClick = onCancelar,
                tipo = TipoBoton.Secundario,
                tamano = TamanoBoton.Pequeno,
                habilitado = !enviando,
            )
            Boton(
                texto = if (enviando) "Publicando…" else "Publicar",
                onClick = { confirmando = true },
                tamano = TamanoBoton.Pequeno,
                habilitado = !enviando && titulo.isNotBlank() && texto.isNotBlank(),
            )
        }
    }

    if (confirmando) {
        val destino = grupos.filter { it.id in grupoIds }.joinToString { it.nombre }.ifEmpty { "Todos" }
        DialogoConfirmacion(
            titulo = "¿Publicar?",
            texto = "La verán: $destino. Una vez publicada, no se podrá borrar.",
            accion = "Publicar",
            onConfirmar = {
                confirmando = false
                onPublicar(PeticionPublicacion(titulo.trim(), texto.trim(), etiquetaId, grupoIds))
            },
            onCancelar = { confirmando = false },
        )
    }
}

@Composable
private fun Opciones(titulo: String, contenido: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(titulo, style = PlTema.tipografia.etiqueta, color = PlTema.colores.textPrimary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) { contenido() }
    }
}