package com.trestristestriggers.gestionpla.solicitudes.modelo;

import com.trestristestriggers.gestionpla.comun.ConversorEnumBd;
import jakarta.persistence.Converter;

@Converter
public class EstadoSolicitudConverter extends ConversorEnumBd<EstadoSolicitud> {
    public EstadoSolicitudConverter() {
        super(EstadoSolicitud.class);
    }
}
