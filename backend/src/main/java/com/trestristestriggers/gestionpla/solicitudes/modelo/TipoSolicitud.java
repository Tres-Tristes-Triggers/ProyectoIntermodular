package com.trestristestriggers.gestionpla.solicitudes.modelo;

import com.trestristestriggers.gestionpla.comun.ValorBd;

/** solicitud.tipo (ck_solicitud_tipo). */
public enum TipoSolicitud implements ValorBd {
    CAMBIO_TURNO("cambio_turno"),
    VACACIONES("vacaciones"),
    DIA_LIBRE("dia_libre"),
    PERMISO("permiso"),
    BAJA_MEDICA("baja_medica");

    private final String valor;

    TipoSolicitud(String valor) {
        this.valor = valor;
    }

    @Override
    public String valor() {
        return valor;
    }
}
