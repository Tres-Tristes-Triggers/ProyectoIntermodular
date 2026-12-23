package com.trestristestriggers.gestionpla.bandejas.dto;

import java.time.OffsetDateTime;

public record PublicacionResumenDTO(
        Long id,
        String titulo,
        AutorDTO autor,
        OffsetDateTime publicadaEn,
        EtiquetaDTO etiqueta,
        boolean tieneAdjuntos
) {
}
