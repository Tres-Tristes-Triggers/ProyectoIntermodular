package com.trestristestriggers.gestionpla.solicitudes.modelo;

import com.trestristestriggers.gestionpla.comun.ConversorEnumBd;
import jakarta.persistence.Converter;

@Converter
public class TipoSolicitudConverter extends ConversorEnumBd<TipoSolicitud> {
    public TipoSolicitudConverter() {
        super(TipoSolicitud.class);
    }
}
