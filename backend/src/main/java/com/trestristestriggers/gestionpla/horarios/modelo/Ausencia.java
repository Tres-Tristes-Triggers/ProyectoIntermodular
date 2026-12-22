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
 * Tabla ausencia. El usuario no trabaja entre dos fechas (fecha_fin nula = baja abierta). Copia de
 * datos de la solicitud (solicitud_id).
 */
@Entity
@Table(name = "ausencia")
@Getter
@Setter
@NoArgsConstructor
public class Ausencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private Long usuarioId;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(name = "solicitud_id", nullable = false, updatable = false)
    private Long solicitudId;
}
