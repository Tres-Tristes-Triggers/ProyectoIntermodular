package com.trestristestriggers.gestionpla.usuarios.seguridad;

import com.trestristestriggers.gestionpla.comun.error.ApiException;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class UsuarioActualResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parametro) {
        return parametro.getParameterType().equals(UsuarioActual.class);
    }

    @Override
    public Object resolveArgument(
            MethodParameter parametro,
            ModelAndViewContainer contenedor,
            NativeWebRequest peticion,
            WebDataBinderFactory enlazador
    ) {
        Object actual = peticion.getAttribute(
                FiltroAutenticacion.USUARIO_ACTUAL,
                RequestAttributes.SCOPE_REQUEST
        );

        if (actual == null) {
            throw ApiException.noAutenticado();
        }

        return actual;
    }
}