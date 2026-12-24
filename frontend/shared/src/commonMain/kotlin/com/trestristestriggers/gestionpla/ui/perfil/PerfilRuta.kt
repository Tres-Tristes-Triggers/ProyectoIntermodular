package com.trestristestriggers.gestionpla.ui.perfil

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trestristestriggers.gestionpla.red.ClienteApi

@Composable
fun PerfilRuta(cliente: ClienteApi, usuarioId: Long, modifier: Modifier = Modifier, onVolver: () -> Unit = {}){

    val vm = viewModel(key = "perfil-${usuarioId}"){
        PerfilViewModel(PerfilApi(cliente))
    }

    LaunchedEffect(usuarioId){
        vm.cargar(usuarioId)
    }

    Column(modifier = modifier) {
        Button(onClick = onVolver) {
            Text("Volver")
        }

        when {
            vm.cargando -> CircularProgressIndicator()

            vm.ficha == null -> Text(vm.error ?: "Cargando perfil...")

            else -> {
                PantallaPerfil(vm.ficha!!, vm.foto)

                if (vm.guardandoFoto){
                    Text("Guardando foto...")
                }else{
                    SelectorFoto(onFoto = vm::cambiarFoto)
                }

                vm.error?.let { Text(it) }
            }
        }
    }

}