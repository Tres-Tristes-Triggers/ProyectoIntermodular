package com.trestristestriggers.gestionpla.horarios.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tabla turno. Franja horaria. Si hora_fin es menor que hora_inicio acaba al día siguiente. Las horas
 * no se pueden cambiar (pl_app solo actualiza el nombre).
 */
@Entity
@Table(name = "turno")
@Getter
@Setter
@NoArgsConstructor
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "hora_inicio", nullable = false, updatable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false, updatable = false)
    private LocalTime horaFin;
}
