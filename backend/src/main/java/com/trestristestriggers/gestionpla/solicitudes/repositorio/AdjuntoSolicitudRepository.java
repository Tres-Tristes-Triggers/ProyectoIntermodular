package com.trestristestriggers.gestionpla.solicitudes.repositorio;

import com.trestristestriggers.gestionpla.solicitudes.dto.AdjuntoSolicitudDTO;
import com.trestristestriggers.gestionpla.solicitudes.modelo.AdjuntoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AdjuntoSolicitudRepository extends JpaRepository<AdjuntoSolicitud, Long> {

    @Query("""
            SELECT new com.trestristestriggers.gestionpla.solicitudes.dto.AdjuntoSolicitudDTO(
                a.id, a.nombreArchivo, a.tipoMime)
            FROM AdjuntoSolicitud a
            WHERE a.solicitudId = :solicitudId
            ORDER BY a.id
            """)
    List<AdjuntoSolicitudDTO> findAllSinContenido(Long solicitudId);
}
