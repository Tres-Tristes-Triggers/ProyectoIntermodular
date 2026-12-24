package com.trestristestriggers.gestionpla.ui.inicio

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trestristestriggers.gestionpla.red.ClienteApi
@Composable
fun InicioRuta(cliente: ClienteApi, usuarioId: Long, modifier: Modifier = Modifier, onVerPerfil: () -> Unit = {}) {

    val vm = viewModel(key = "inicio-${usuarioId}"){
        InicioViewModel(InicioApi(cliente))
    }

    LaunchedEffect(usuarioId){
        vm.cargar()
    }

    when {
        vm.cargando -> CircularProgressIndicator(modifier = modifier)
        vm.error != null -> Text(vm.error.orEmpty(), modifier = modifier)
        vm.inicio != null -> PantallaInicio(modifier, vm.inicio, onVerPerfil)
    }
}