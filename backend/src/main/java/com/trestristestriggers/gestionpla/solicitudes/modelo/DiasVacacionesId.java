package com.trestristestriggers.gestionpla.solicitudes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Clave compuesta de dias_vacaciones: usuario y año al que pertenecen los días (se usan hasta el 31 de enero siguiente). */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class DiasVacacionesId implements Serializable {

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "anio")
    private int anio;

    public DiasVacacionesId(Long usuarioId, int anio) {
        this.usuarioId = usuarioId;
        this.anio = anio;
    }
}
