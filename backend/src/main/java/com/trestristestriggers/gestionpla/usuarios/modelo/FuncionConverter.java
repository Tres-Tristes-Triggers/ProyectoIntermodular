package com.trestristestriggers.gestionpla.usuarios.modelo;

import com.trestristestriggers.gestionpla.comun.ConversorEnumBd;
import jakarta.persistence.Converter;

@Converter
public class FuncionConverter extends ConversorEnumBd<Funcion> {
    public FuncionConverter() {
        super(Funcion.class);
    }
}
