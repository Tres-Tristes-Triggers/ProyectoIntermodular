package com.trestristestriggers.gestionpla.solicitudes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tabla dias_vacaciones: límite anual de un usuario cuando difiere de 22 días (si no hay fila, son 22).
 * Los días gastados no se guardan: se calculan a partir de las solicitudes.
 */
@Entity
@Table(name = "dias_vacaciones")
@Getter
@Setter
@NoArgsConstructor
public class DiasVacaciones {

    @EmbeddedId
    private DiasVacacionesId id;

    @Column(nullable = false)
    private int dias;
}
