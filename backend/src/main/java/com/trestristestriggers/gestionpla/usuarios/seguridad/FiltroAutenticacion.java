package com.trestristestriggers.gestionpla.usuarios.seguridad;


import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.servicio.AutenticacionServicio;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
public class FiltroAutenticacion extends OncePerRequestFilter {

    private final AutenticacionServicio autenticacion;
    private final HandlerExceptionResolver resolvedorErrores;
    public static final String USUARIO_ACTUAL = "usuario_actual";;

    public FiltroAutenticacion(AutenticacionServicio autenticacion, @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolvedorErrores) {
        this.autenticacion = autenticacion;
        this.resolvedorErrores = resolvedorErrores;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest peticion) {
        String ruta = peticion.getServletPath();

        return !ruta.startsWith("/api/")
                || ("POST".equals(peticion.getMethod())
                && (ruta.equals("/api/auth/login")
                || ruta.equals("/api/admin/login")));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest peticion,
            HttpServletResponse respuesta,
            FilterChain cadena
    ) throws ServletException, IOException {
        String cabecera = peticion.getHeader("Authorization");;
        UsuarioActual actual;

        try {
            if (cabecera == null || !cabecera.startsWith("Bearer ")) {
                throw ApiException.noAutenticado();
            }

            String token = cabecera.substring("Bearer ".length());
            actual = autenticacion.identificar(token);
            autenticacion.comprobarCambioContrasena(actual, peticion.getServletPath());
            autenticacion.comprobarAccesoJefatura(actual, peticion.getServletPath(), peticion.getMethod());
        } catch (ApiException error) {
           resolvedorErrores.resolveException(peticion, respuesta, null, error);
           return;
        }

        peticion.setAttribute(USUARIO_ACTUAL, actual);
        cadena.doFilter(peticion, respuesta);
    }

}
