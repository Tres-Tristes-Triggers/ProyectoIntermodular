package com.trestristestriggers.gestionpla.bandejas.repositorio;

import com.trestristestriggers.gestionpla.bandejas.dto.AdjuntoDTO;
import com.trestristestriggers.gestionpla.bandejas.modelo.Adjunto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AdjuntoRepository extends JpaRepository<Adjunto, Long> {

    boolean existsByPublicacionId(Long publicacionId);

    @Query("""
            SELECT new com.trestristestriggers.gestionpla.bandejas.dto.AdjuntoDTO(
                a.id, a.nombreArchivo, a.tipoMime)
            FROM Adjunto a
            WHERE a.publicacionId = :publicacionId
            ORDER BY a.id
            """)
    List<AdjuntoDTO> findAllSinContenido(@Param("publicacionId") Long publicacionId);
}
