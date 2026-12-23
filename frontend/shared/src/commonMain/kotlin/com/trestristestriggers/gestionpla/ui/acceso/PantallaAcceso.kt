package com.trestristestriggers.gestionpla.ui.acceso

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trestristestriggers.gestionpla.sesion.Sesion
import com.trestristestriggers.gestionpla.ui.componentes.Boton
import com.trestristestriggers.gestionpla.ui.componentes.CampoAcceso
import com.trestristestriggers.gestionpla.ui.componentes.PlIcono

@Composable
fun PantallaAcceso(sesion: Sesion, aviso: String?) {
    val vm = viewModel { AccesoViewModel(sesion) }
    MarcoAcceso {
        TextoAcceso("Identifícate")
        CampoAcceso(
            valor = vm.nip,
            onValorCambio = { vm.nip = it },
            modifier = Modifier.fillMaxWidth(),
            tipoTeclado = KeyboardType.Text,   // el personal de jefatura puede tener letras
            onIntro = vm::entrar,
        )
        CampoAcceso(
            valor = vm.contrasena,
            onValorCambio = { vm.contrasena = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = "Introduzca contraseña",
            icono = PlIcono.Llave,
            oculto = true,
            onIntro = vm::entrar,
        )
        (vm.error ?: aviso)?.let { ErrorAcceso(it) }
        Boton(
            texto = if (vm.enviando) "Entrando…" else "Acceder",
            onClick = vm::entrar,
            modifier = Modifier.fillMaxWidth(),
            habilitado = !vm.enviando,
        )
    }
}