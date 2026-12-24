package com.trestristestriggers.gestionpla.ui.bandejas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.ui.acceso.ErrorAcceso
import com.trestristestriggers.gestionpla.ui.componentes.Boton

@Composable
fun PantallaBandejas(api: ClienteApi, usuarioId: Long, modifier: Modifier = Modifier) {
    // La clave evita que, al cambiar de cuenta, se vea lo que cargó la anterior
    val vm = viewModel(key = "bandejas-$usuarioId") { BandejasViewModel(api) }
    LaunchedEffect(vm) {
        if (!vm.escribiendo) vm.cargar()
    }

    val abierta = vm.abierta
    val error = vm.error
    when {
        vm.escribiendo -> FormularioPublicacion(
            etiquetas = vm.etiquetas,
            grupos = vm.grupos,
            enviando = vm.cargando,
            error = error,
            onCancelar = vm::cancelar,
            onPublicar = vm::publicar,
            modifier = modifier,
        )
        error != null -> Column(
            modifier = modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ErrorAcceso(error)
            Boton("Reintentar", vm::cargar)
        }
        abierta != null -> DetallePublicacion(abierta, vm::volver, modifier)
        else -> ListaPublicaciones(
            etiquetas = vm.etiquetas,
            etiquetaId = vm.etiquetaId,
            publicaciones = vm.publicaciones,
            pagina = vm.pagina,
            totalPaginas = vm.totalPaginas,
            cargando = vm.cargando,
            onFiltrar = vm::filtrar,
            onPagina = vm::irAPagina,
            onAbrir = vm::abrir,
            onNueva = vm::nueva,
            modifier = modifier,
        )
    }
}