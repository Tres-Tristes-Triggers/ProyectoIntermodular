package com.trestristestriggers.gestionpla.solicitudes.repositorio;

import com.trestristestriggers.gestionpla.solicitudes.modelo.EstadoSolicitud;
import com.trestristestriggers.gestionpla.solicitudes.modelo.Solicitud;
import com.trestristestriggers.gestionpla.solicitudes.modelo.TipoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    List<Solicitud> findAllBySolicitanteIdAndTipoAndEstadoIn(Long solicitanteId, TipoSolicitud tipo,
                                                             Collection<EstadoSolicitud> estados);

    @Query("""
            SELECT s
            FROM Solicitud s
            WHERE s.solicitanteId = :usuarioId OR s.companeroId = :usuarioId
            ORDER BY s.creadaEn DESC, s.id DESC
            """)
    List<Solicitud> findAllMias(Long usuarioId);

    @Query("""
            SELECT COUNT(s) > 0
            FROM Solicitud s
            WHERE (s.solicitanteId = :usuarioId OR s.companeroId = :usuarioId)
              AND s.estado IN :estados
              AND s.fechaInicio <= :hasta
              AND (s.fechaFin IS NULL OR s.fechaFin >= :desde)
            """)
    boolean existsSolape(Long usuarioId, LocalDate desde, LocalDate hasta, Collection<EstadoSolicitud> estados);

}
