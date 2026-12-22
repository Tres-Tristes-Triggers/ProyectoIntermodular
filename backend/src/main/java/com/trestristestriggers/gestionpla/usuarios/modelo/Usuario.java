package com.trestristestriggers.gestionpla.usuarios.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tabla usuario (cualquier rango; nunca se borra, se da de baja con activo = false).
 * Las relaciones con otras tablas se guardan como id (grupoId...), no como objetos: cada módulo
 * resuelve lo que necesita con su repositorio y las claves ajenas las impone la base.
 * La columna foto (bytea) no está mapeada a propósito: se cargaría en cada consulta. Cuando se
 * implemente la foto, hacerlo con una consulta aparte.
 */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nip;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellidos;

    /** Hash BCrypt; nunca se devuelve en una respuesta. */
    @Column(name = "hash_contrasena", nullable = false)
    private String hashContrasena;

    @Column(name = "debe_cambiar_contrasena", nullable = false)
    private boolean debeCambiarContrasena = true;

    @Convert(converter = RangoConverter.class)
    @Column(nullable = false)
    private Rango rango = Rango.AGENTE;

    @Convert(converter = FuncionConverter.class)
    private Funcion funcion;

    @Column(name = "funcion_grupo_id")
    private Long funcionGrupoId;

    @Column(name = "grupo_id")
    private Long grupoId;

    /** Columna generada por la base (rango distinto de agente): no se escribe, y Hibernate la relee tras alta o cambio. */
    @org.hibernate.annotations.Generated(event = {org.hibernate.generator.EventType.INSERT, org.hibernate.generator.EventType.UPDATE})
    @Column(name = "en_administracion", insertable = false, updatable = false)
    private boolean enAdministracion;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "avisar_sin_preaviso", nullable = false)
    private boolean avisarSinPreaviso = false;

    private String correo;
}
