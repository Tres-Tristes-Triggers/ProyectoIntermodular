package com.trestristestriggers.gestionpla.horarios.dto;

public record UsuarioResumenDto(
        Long id,
        String nip,
        String nombre,
        String apellidos,
        String rango,
        String funcion
) {
}
