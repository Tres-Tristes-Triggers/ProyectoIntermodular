package com.trestristestriggers.gestionpla.horarios.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

/**
 * Tabla voluntario. Inscripción de un usuario en la lista de voluntarios para coberturas. Se crea y se
 * borra (desapuntarse).
 */
@Entity
@Immutable
@Table(name = "voluntario")
@Getter
@Setter
@NoArgsConstructor
public class Voluntario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "inscrito_en", nullable = false)
    private Instant inscritoEn = Instant.now();
}
