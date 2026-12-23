package com.trestristestriggers.gestionpla.usuarios.dto;

public record FichaPublicaDto(
        Long id,
        String nip,
        String nombre,
        String apellidos,
        String rango,
        String funcion,
        GrupoDto grupo,
        boolean tieneFoto
) {
}
