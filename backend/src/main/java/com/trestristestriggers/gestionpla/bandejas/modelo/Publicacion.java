package com.trestristestriggers.gestionpla.bandejas.modelo;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Tabla publicacion: novedad publicada una vez por cualquier usuario; no se edita ni se borra.
 * Sin grupos destinatarios la ven todos; con grupos, solo ellos (tabla publicacion_grupo, aquí gruposIds).
 */
@Entity
@Immutable
@Table(name = "publicacion")
@Getter
@Setter
@NoArgsConstructor
public class Publicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "autor_id", nullable = false)
    private Long autorId;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String texto;

    @Column(name = "publicada_en", nullable = false)
    private Instant publicadaEn = Instant.now();

    /** Objeto JSON opcional (jsonb). Nada que decida permisos o destinatarios va aquí dentro. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> datos;

    @Column(name = "etiqueta_id")
    private Long etiquetaId;

    /** Ids de los grupos destinatarios; vacío = para todos. */
    @ElementCollection
    @CollectionTable(name = "publicacion_grupo", joinColumns = @JoinColumn(name = "publicacion_id"))
    @Column(name = "grupo_id", nullable = false)
    private Set<Long> gruposIds = new HashSet<>();
}
