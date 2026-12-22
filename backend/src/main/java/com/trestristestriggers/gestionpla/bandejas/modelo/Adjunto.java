package com.trestristestriggers.gestionpla.bandejas.modelo;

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
 * Tabla adjunto. Archivo (JPEG, PNG o PDF, hasta 10 MB) adjunto a una publicación. Para listar, usa
 * una consulta que no traiga contenido.
 */
@Entity
@Immutable
@Table(name = "adjunto")
@Getter
@Setter
@NoArgsConstructor
public class Adjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "publicacion_id", nullable = false)
    private Long publicacionId;

    @Column(name = "nombre_archivo", nullable = false)
    private String nombreArchivo;

    @Column(name = "tipo_mime", nullable = false)
    private String tipoMime;

    @Column(name = "contenido", nullable = false)
    private byte[] contenido;
}
