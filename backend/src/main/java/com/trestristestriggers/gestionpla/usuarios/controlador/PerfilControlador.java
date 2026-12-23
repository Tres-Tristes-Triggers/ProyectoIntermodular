package com.trestristestriggers.gestionpla.usuarios.controlador;

import com.trestristestriggers.gestionpla.usuarios.seguridad.UsuarioActual;
import com.trestristestriggers.gestionpla.usuarios.servicio.PerfilServicio;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PerfilControlador {

    private final PerfilServicio perfil;

    public PerfilControlador(PerfilServicio perfil) {
        this.perfil = perfil;
    }

    @GetMapping("/api/usuarios/{id}")
    public Object obtenerFicha(@PathVariable Long id, UsuarioActual actual){
        return perfil.obtenerFicha(id, actual.usuarioId());
    }

}
