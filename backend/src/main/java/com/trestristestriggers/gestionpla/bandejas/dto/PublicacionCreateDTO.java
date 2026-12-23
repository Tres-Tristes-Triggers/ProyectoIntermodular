package com.trestristestriggers.gestionpla.bandejas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record PublicacionCreateDTO(
        @NotBlank(message = "El título no puede estar vacío")
        String titulo,

        String texto,

        Long etiquetaId,

        Set<@NotNull(message = "El grupo no puede ser nulo") Long> grupoIds
) {
}
