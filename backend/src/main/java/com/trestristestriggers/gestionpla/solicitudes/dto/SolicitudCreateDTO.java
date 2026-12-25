package com.trestristestriggers.gestionpla.solicitudes.dto;

import com.trestristestriggers.gestionpla.solicitudes.modelo.TipoSolicitud;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SolicitudCreateDTO(
        @NotNull(message = "Falta el tipo de solicitud")
        TipoSolicitud tipo,

        @NotNull(message = "Falta la fecha de inicio")
        LocalDate fechaInicio,

        LocalDate fechaFin,

        Long tipoPermisoId,

        Long companeroId,

        String justificacion
) {
}
