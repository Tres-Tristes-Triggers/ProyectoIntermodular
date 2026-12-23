package com.trestristestriggers.gestionpla.usuarios.dto;

public record GrupoResponseDTO(
        Long id,
        String nombre,
        boolean esAdministracion,
        boolean activo,
        long miembros
) {
}
