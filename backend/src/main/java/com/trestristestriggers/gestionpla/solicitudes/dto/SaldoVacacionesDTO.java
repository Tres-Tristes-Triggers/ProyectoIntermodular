package com.trestristestriggers.gestionpla.solicitudes.dto;

public record SaldoVacacionesDTO(
        int anio,
        int total,
        int gastados,
        int pendientes,
        int disponibles
) {}
