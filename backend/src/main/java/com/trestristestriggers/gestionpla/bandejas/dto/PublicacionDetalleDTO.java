package com.trestristestriggers.gestionpla.bandejas.dto;

import com.trestristestriggers.gestionpla.usuarios.dto.GrupoDto;

import java.time.OffsetDateTime;
import java.util.List;

public record PublicacionDetalleDTO(
        Long id,
        String titulo,
        AutorDTO autor,
        OffsetDateTime publicadaEn,
        EtiquetaDTO etiqueta,
        boolean tieneAdjuntos,
        String texto,
        List<GrupoDto> grupos,
        List<AdjuntoDTO> adjuntos
) {
}
