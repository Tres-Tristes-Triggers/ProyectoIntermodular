package com.trestristestriggers.gestionpla.usuarios.dto;

import java.time.OffsetDateTime;
public record LoginRespuesta(
        String token,
        OffsetDateTime caducaEn,
        boolean debeCambiarContrasena,
        UsuarioDto usuario
) {
}
