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
 * Tabla jornada. Un usuario trabaja un turno un día para un grupo: planificada, cobertura
 * (asignada_por_id) o de traslado (traslado_id). Es inmutable salvo el fichaje (entrada_real y
 * salida_real), que es lo único que pl_app puede actualizar.
 */
@Entity
@Table(name = "jornada")
@Getter
@Setter
@NoArgsConstructor
public class Jornada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private Long usuarioId;

    @Column(name = "fecha", nullable = false, updatable = false)
    private LocalDate fecha;

    @Column(name = "turno_id", nullable = false, updatable = false)
    private Long turnoId;

    @Column(name = "grupo_id", nullable = false, updatable = false)
    private Long grupoId;

    @Column(name = "asignada_por_id", updatable = false)
    private Long asignadaPorId;

    @Column(name = "asignada_en", updatable = false)
    private Instant asignadaEn;

    @Column(name = "traslado_id", updatable = false)
    private Long trasladoId;

    @Column(name = "entrada_real")
    private Instant entradaReal;

    @Column(name = "salida_real")
    private Instant salidaReal;
}
