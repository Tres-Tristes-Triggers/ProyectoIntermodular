package com.trestristestriggers.gestionpla.horarios.dto;


public record TurnoDto(
        Long id,
        String nombre,
        String horaInicio,
        String horaFin
) {
}