package com.trestristestriggers.gestionpla.ui.inicio

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trestristestriggers.gestionpla.red.ClienteApi
import com.trestristestriggers.gestionpla.ui.perfil.PerfilApi
import com.trestristestriggers.gestionpla.ui.perfil.PerfilViewModel
@Composable
fun InicioRuta(cliente: ClienteApi, usuarioId: Long, modifier: Modifier = Modifier, onVerPerfil: () -> Unit = {}) {

    val vm = viewModel(key = "inicio-${usuarioId}"){
        InicioViewModel(InicioApi(cliente))
    }
    val perfilVm = viewModel(key = "perfil-${usuarioId}") {
        PerfilViewModel(PerfilApi(cliente))
    }

    LaunchedEffect(usuarioId){
        vm.cargar()
        perfilVm.cargar(usuarioId)
    }

    when {
        vm.cargando -> CircularProgressIndicator(modifier = modifier)
        vm.error != null -> Text(vm.error.orEmpty(), modifier = modifier)
        vm.inicio != null -> PantallaInicio(
            modifier = modifier,
            inicio = vm.inicio,
            onVerPerfil = onVerPerfil,
            foto = perfilVm.foto
        )
    }
}