package com.trestristestriggers.gestionpla.bandejas.repositorio;

import com.trestristestriggers.gestionpla.bandejas.modelo.Publicacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PublicacionRepository extends JpaRepository<Publicacion, Long> {

    @Query("""
            SELECT p
            FROM Publicacion p
            WHERE (p.gruposIds IS EMPTY
                OR :grupoId MEMBER OF p.gruposIds
                OR p.autorId = :usuarioId)
              AND (:etiquetaId IS NULL OR p.etiquetaId = :etiquetaId)
            ORDER BY p.publicadaEn DESC, p.id DESC
            """)
    Page<Publicacion> findAllVisibles(
            @Param("usuarioId") Long usuarioId,
            @Param("grupoId") Long grupoId,
            @Param("etiquetaId") Long etiquetaId,
            Pageable pageable
    );

}
