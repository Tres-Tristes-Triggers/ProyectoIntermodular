package com.trestristestriggers.gestionpla.horarios.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tabla patron_semana. Una posición del ciclo de un patrón (desde 1): un turno, o libre si turno_id es
 * nulo.
 */
@Entity
@Table(name = "patron_semana")
@Getter
@Setter
@NoArgsConstructor
public class PatronSemana {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patron_id", nullable = false, updatable = false)
    private Long patronId;

    @Column(name = "posicion", nullable = false, updatable = false)
    private int posicion;

    @Column(name = "turno_id")
    private Long turnoId;
}
