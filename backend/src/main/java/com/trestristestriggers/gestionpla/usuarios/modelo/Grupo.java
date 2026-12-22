package com.trestristestriggers.gestionpla.usuarios.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Tabla grupo. pl_app solo puede insertar nombre y activo: es_administracion se fija al desplegar (02-permisos.sql). */
@Entity
@Table(name = "grupo")
@Getter
@Setter
@NoArgsConstructor
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    /** Solo lectura: la base la fija y pl_app no tiene permiso para escribirla. */
    @Column(name = "es_administracion", insertable = false, updatable = false)
    private boolean esAdministracion;

    @Column(nullable = false)
    private boolean activo = true;
}
