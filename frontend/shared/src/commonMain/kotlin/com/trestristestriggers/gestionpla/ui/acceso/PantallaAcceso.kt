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

// Solo para desarrollo: ponerlo a false antes de entregar
private const val MOSTRAR_ACCESOS_DE_PRUEBA = true

// Cuentas ficticias de database/desarrollo/04-datos-ficticios.sql
private const val ACCESOS_DE_PRUEBA = """Agente: 10003
Inspector: 90003
Intendente: 90002
Jefatura: 90001
Primer acceso: 10042
Contraseña de todos: Prueba2027!"""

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
        if (MOSTRAR_ACCESOS_DE_PRUEBA) TextoAcceso(ACCESOS_DE_PRUEBA)
    }
}
