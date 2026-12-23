package com.trestristestriggers.gestionpla.usuarios.controlador;

import com.trestristestriggers.gestionpla.usuarios.dto.CambioContrasenaPeticion;
import com.trestristestriggers.gestionpla.usuarios.dto.LoginPeticion;
import com.trestristestriggers.gestionpla.usuarios.dto.LoginRespuesta;
import com.trestristestriggers.gestionpla.usuarios.dto.UsuarioActualRespuesta;
import com.trestristestriggers.gestionpla.usuarios.seguridad.UsuarioActual;
import com.trestristestriggers.gestionpla.usuarios.servicio.AutenticacionServicio;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AutenticacionControlador {

    private final AutenticacionServicio autenticacion;

    public AutenticacionControlador(AutenticacionServicio autenticacion) {
        this.autenticacion = autenticacion;
    }

    @PostMapping("/login")
    public LoginRespuesta login(@RequestBody LoginPeticion peticion) {
        return autenticacion.login(peticion);
    }

    @GetMapping("/yo")
    public UsuarioActualRespuesta yo(UsuarioActual actual) {
        return autenticacion.obtenerUsuarioActual(actual);
    }

    @PostMapping("/contrasena")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarContrasena(
            UsuarioActual actual,
            @RequestBody CambioContrasenaPeticion peticion
    ) {
        autenticacion.cambiarContrasena(actual, peticion);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cerrarSesion(UsuarioActual actual) {
        autenticacion.cerrarSesion(actual);
    }
}