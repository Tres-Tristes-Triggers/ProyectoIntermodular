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
import org.hibernate.annotations.Immutable;

/**
 * Tabla sustitucion. Efecto de un intercambio aprobado: el sustituto ejecuta la jornada del titular.
 * Se crea y se borra, no se edita.
 */
@Entity
@Immutable
@Table(name = "sustitucion")
@Getter
@Setter
@NoArgsConstructor
public class Sustitucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "jornada_id", nullable = false)
    private Long jornadaId;

    @Column(name = "sustituto_id", nullable = false)
    private Long sustitutoId;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;
}
