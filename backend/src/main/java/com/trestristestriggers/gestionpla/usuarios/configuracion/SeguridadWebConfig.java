package com.trestristestriggers.gestionpla.usuarios.configuracion;

import com.trestristestriggers.gestionpla.usuarios.seguridad.InterceptorRangos;
import com.trestristestriggers.gestionpla.usuarios.seguridad.UsuarioActualResolver;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SeguridadWebConfig implements WebMvcConfigurer {

    private final InterceptorRangos interceptorRangos;
    private final UsuarioActualResolver usuarioActualResolver;

    public SeguridadWebConfig(
            InterceptorRangos interceptorRangos,
            UsuarioActualResolver usuarioActualResolver
    ) {
        this.interceptorRangos = interceptorRangos;
        this.usuarioActualResolver = usuarioActualResolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(interceptorRangos);
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolutores) {
        resolutores.add(usuarioActualResolver);
    }
}