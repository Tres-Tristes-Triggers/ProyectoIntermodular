package com.trestristestriggers.gestionpla.horarios.controlador;

import com.trestristestriggers.gestionpla.horarios.dto.InicioDto;
import com.trestristestriggers.gestionpla.horarios.servicio.InicioServicio;
import com.trestristestriggers.gestionpla.usuarios.seguridad.UsuarioActual;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InicioControlador {

    private final InicioServicio inicio;

    public InicioControlador(InicioServicio inicio) {
        this.inicio = inicio;
    }

    @GetMapping("/api/inicio")
    public InicioDto obtenerInicio(UsuarioActual actual) {
        return inicio.obtenerInicio(actual.usuarioId());
    }
}