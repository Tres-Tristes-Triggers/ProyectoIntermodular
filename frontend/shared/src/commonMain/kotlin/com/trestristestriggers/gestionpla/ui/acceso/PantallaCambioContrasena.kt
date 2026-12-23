package com.trestristestriggers.gestionpla.ui.acceso

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trestristestriggers.gestionpla.sesion.Sesion
import com.trestristestriggers.gestionpla.ui.componentes.Boton
import com.trestristestriggers.gestionpla.ui.componentes.CampoAcceso
import com.trestristestriggers.gestionpla.ui.componentes.PlIcono
import com.trestristestriggers.gestionpla.ui.tema.PlTema

@Composable
fun PantallaCambioContrasena(sesion: Sesion) {
    val vm = viewModel { CambioContrasenaViewModel(sesion) }
    MarcoAcceso {
        TextoAcceso("Es tu primer acceso: elige una contraseña nueva, de al menos 8 caracteres")
        CampoContrasena("Contraseña actual", vm.actual, { vm.actual = it }, vm::cambiar)
        CampoContrasena("Nueva contraseña", vm.nueva, { vm.nueva = it }, vm::cambiar)
        CampoContrasena("Confirmar contraseña", vm.repetida, { vm.repetida = it }, vm::cambiar)
        vm.error?.let {
            ErrorAcceso(it)
        }
        Boton(
            texto = if (vm.enviando) "Guardando..." else "Cambiar contraseña",
            onClick = vm::cambiar,
            modifier = Modifier.fillMaxWidth(),
            habilitado = !vm.enviando,
        )
        TextButton(onClick = vm::salir) {
            Text("Cerrar sesión", color = PlTema.colores.textOnBrand)
        }
    }
}

@Composable
private fun CampoContrasena(texto: String, valor: String, onCambio: (String) -> Unit, onIntro: () -> Unit) {
    CampoAcceso(
        valor = valor,
        onValorCambio = onCambio,
        modifier = Modifier.fillMaxWidth(),
        placeholder = texto,
        icono = PlIcono.Llave,
        oculto = true,
        onIntro = onIntro,
    )
}