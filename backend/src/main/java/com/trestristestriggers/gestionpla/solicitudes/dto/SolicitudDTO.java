package com.trestristestriggers.gestionpla.solicitudes.dto;

import com.trestristestriggers.gestionpla.horarios.dto.UsuarioResumenDto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record SolicitudDTO(
        Long id,
        String tipo,
        String estado,
        UsuarioResumenDto solicitante,
        UsuarioResumenDto companero,
        TipoPermisoDTO tipoPermiso,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String justificacion,
        OffsetDateTime creadaEn,
        Boolean companeroAcepta,
        OffsetDateTime companeroRespondioEn,
        UsuarioResumenDto primerRevisor,
        OffsetDateTime primeraRevisionEn,
        UsuarioResumenDto revisorFinal,
        OffsetDateTime revisionFinalEn,
        String motivoRechazo,
        UsuarioResumenDto cerradaPor,
        OffsetDateTime cerradaEn,
        List<AdjuntoSolicitudDTO> adjuntos
) {
}
