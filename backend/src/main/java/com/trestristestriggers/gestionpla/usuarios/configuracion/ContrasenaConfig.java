package com.trestristestriggers.gestionpla.usuarios.configuracion;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class ContrasenaConfig {

    @Bean
    public BCryptPasswordEncoder codificadorContrasena(){
        return new BCryptPasswordEncoder();
    }
}
