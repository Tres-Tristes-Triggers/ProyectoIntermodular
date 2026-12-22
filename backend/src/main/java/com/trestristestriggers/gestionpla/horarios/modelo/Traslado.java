package com.trestristestriggers.gestionpla.horarios.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tabla traslado. Traslado temporal de un usuario a otro grupo entre dos fechas. Solo se puede acortar
 * (fecha_fin) o borrar.
 */
@Entity
@Table(name = "traslado")
@Getter
@Setter
@NoArgsConstructor
public class Traslado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private Long usuarioId;

    @Column(name = "grupo_id", nullable = false, updatable = false)
    private Long grupoId;

    @Column(name = "fecha_inicio", nullable = false, updatable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "creado_por_id", nullable = false, updatable = false)
    private Long creadoPorId;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();
}
