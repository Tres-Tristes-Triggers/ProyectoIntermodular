package com.trestristestriggers.gestionpla.horarios.dto;

import com.trestristestriggers.gestionpla.usuarios.dto.GrupoDto;
import java.time.LocalDate;

public record JornadaInicioDto(
        Long id,
        LocalDate fecha,
        TurnoDto turno,
        GrupoDto grupo,
        String origen
) {
}