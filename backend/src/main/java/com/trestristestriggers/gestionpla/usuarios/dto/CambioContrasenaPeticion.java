package com.trestristestriggers.gestionpla.usuarios.dto;

public record CambioContrasenaPeticion(
        String contrasenaActual,
        String contrasenaNueva
) {
}
