package com.trestristestriggers.gestionpla.solicitudes.modelo;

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
 * Tabla tipo_permiso. Lista corta de permisos y licencias del convenio (carga inicial en
 * 03-datos-iniciales.sql). Solo lectura. es_derecho = se admite siempre; falso = licencia que puede
 * denegarse.
 */
@Entity
@Immutable
@Table(name = "tipo_permiso")
@Getter
@Setter
@NoArgsConstructor
public class TipoPermiso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "es_derecho", nullable = false)
    private boolean esDerecho;
}
