package com.trestristestriggers.gestionpla.usuarios.seguridad;

import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.usuarios.servicio.AutenticacionServicio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class InterceptorRangos implements HandlerInterceptor {

    private final AutenticacionServicio autenticacion;

    public InterceptorRangos(AutenticacionServicio autenticacion) {
        this.autenticacion = autenticacion;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest peticion,
            HttpServletResponse respuesta,
            Object controlador
    ){
        if (controlador instanceof HandlerMethod metodo){
            SoloRango restriccion = metodo.getMethodAnnotation(SoloRango.class);

            if (restriccion != null){
                UsuarioActual actual = (UsuarioActual) peticion.getAttribute(
                        FiltroAutenticacion.USUARIO_ACTUAL
                );

                if (actual == null){
                    throw ApiException.noAutenticado();
                }

                autenticacion.comprobarRangos(actual, restriccion.value());
            }
        }
        return true;
    }
}
