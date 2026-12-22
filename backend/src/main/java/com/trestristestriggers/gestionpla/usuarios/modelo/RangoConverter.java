package com.trestristestriggers.gestionpla.usuarios.modelo;

import com.trestristestriggers.gestionpla.comun.ConversorEnumBd;
import jakarta.persistence.Converter;

@Converter
public class RangoConverter extends ConversorEnumBd<Rango> {
    public RangoConverter() {
        super(Rango.class);
    }
}
