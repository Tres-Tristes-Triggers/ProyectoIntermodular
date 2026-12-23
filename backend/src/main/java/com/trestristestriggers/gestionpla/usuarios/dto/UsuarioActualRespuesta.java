package com.trestristestriggers.gestionpla.usuarios.dto;

public record UsuarioActualRespuesta(
        boolean debeCambiarContrasena,
        UsuarioDto usuario
) {
}
