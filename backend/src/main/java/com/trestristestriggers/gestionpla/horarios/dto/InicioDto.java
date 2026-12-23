package com.trestristestriggers.gestionpla.horarios.dto;

import com.trestristestriggers.gestionpla.usuarios.dto.GrupoDto;
import java.util.List;

public record InicioDto(
        UsuarioResumenDto usuario,
        GrupoDto grupo,
        JornadaInicioDto jornadaActual,
        JornadaInicioDto proximaJornada,
        List<UsuarioResumenDto> companeros
) {
}