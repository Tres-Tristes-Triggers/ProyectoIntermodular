package com.trestristestriggers.gestionpla.solicitudes.modelo;

import com.trestristestriggers.gestionpla.comun.ValorBd;

/**
 * solicitud.estado (s5_estado_valido). Recorrido: ESPERA_COMPANERO (solo cambio de turno) → PRIMERA_REVISION →
 * REVISION_FINAL → APROBADA o RECHAZADA. CANCELADA y ANULADA cierran la solicitud. La baja médica nace APROBADA.
 */
public enum EstadoSolicitud implements ValorBd {
    ESPERA_COMPANERO("espera_companero"),
    PRIMERA_REVISION("primera_revision"),
    REVISION_FINAL("revision_final"),
    APROBADA("aprobada"),
    RECHAZADA("rechazada"),
    CANCELADA("cancelada"),
    ANULADA("anulada");

    private final String valor;

    EstadoSolicitud(String valor) {
        this.valor = valor;
    }

    @Override
    public String valor() {
        return valor;
    }
}
