package com.trestristestriggers.gestionpla.usuarios.dto;

public record LoginPeticion(
        String nip,
        String contrasena,
        String dispositivo
) {
}
