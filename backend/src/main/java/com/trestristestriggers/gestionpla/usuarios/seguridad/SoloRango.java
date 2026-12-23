package com.trestristestriggers.gestionpla.usuarios.seguridad;

import com.trestristestriggers.gestionpla.usuarios.modelo.Rango;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SoloRango {
    Rango[] value();
}
