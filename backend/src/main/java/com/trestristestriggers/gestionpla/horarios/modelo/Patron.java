package com.trestristestriggers.gestionpla.horarios.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tabla patron. Ciclo de semanas de un grupo (7x7 o 5x2) a partir del cual se genera el cuadrante.
 * generado_hasta es la última fecha con jornadas.
 */
@Entity
@Table(name = "patron")
@Getter
@Setter
@NoArgsConstructor
public class Patron {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grupo_id", nullable = false, updatable = false)
    private Long grupoId;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "dias_semana", nullable = false)
    private int diasSemana;

    @Column(name = "generado_hasta")
    private LocalDate generadoHasta;
}
