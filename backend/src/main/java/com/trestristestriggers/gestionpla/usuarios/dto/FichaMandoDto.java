package com.trestristestriggers.gestionpla.usuarios.dto;

public record FichaMandoDto(
        Long id,
        String nip,
        String nombre,
        String apellidos,
        String rango,
        String funcion,
        GrupoDto grupo,
        boolean tieneFoto,
        String correo,
        boolean activo,
        boolean avisarSinPreaviso
) {
}