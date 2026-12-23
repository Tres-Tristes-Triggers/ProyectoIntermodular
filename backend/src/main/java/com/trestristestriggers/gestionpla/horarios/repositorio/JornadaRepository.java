package com.trestristestriggers.gestionpla.horarios.repositorio;

import com.trestristestriggers.gestionpla.horarios.modelo.Jornada;
import java.time.LocalDate;
import java.util.List;

import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JornadaRepository extends JpaRepository<Jornada, Long> {

    /**
     * Jornadas que hace una persona entre dos fechas (incluidas), en orden: las suyas que no ha cedido
     * en un cambio de turno y las de otros que ha cogido. Incluye coberturas y días de traslado.
     *
     * <ul>
     *   <li>En una jornada cogida a otro, {@code usuarioId} es el del titular, no el de quien pregunta.</li>
     *   <li>No quita los días en que está ausente (vacaciones, permiso, baja): eso se mira en Ausencia.</li>
     *   <li>Un turno de noche está solo en la fecha en que empieza.</li>
     * </ul>
     */
    @Query("""
            SELECT j
            FROM Jornada j
            JOIN Turno t ON t.id = j.turnoId
            LEFT JOIN Sustitucion s ON s.jornadaId = j.id
            WHERE COALESCE(s.sustitutoId, j.usuarioId) = :usuarioId
              AND j.fecha BETWEEN :desde AND :hasta
            ORDER BY j.fecha, t.horaInicio
            """)
    List<Jornada> jornadasQueHace(Long usuarioId, LocalDate desde, LocalDate hasta);

    @Query("""
        SELECT DISTINCT u
        FROM Jornada j
        LEFT JOIN Sustitucion s ON s.jornadaId = j.id
        JOIN Usuario u ON u.id = COALESCE(s.sustitutoId, j.usuarioId)
        WHERE j.fecha = :fecha
          AND j.grupoId = :grupoId
          AND j.turnoId = :turnoId
          AND u.id <> :usuarioId
          AND NOT EXISTS (
              SELECT a.id FROM Ausencia a
              WHERE a.usuarioId = u.id
                AND a.fechaInicio <= :fecha
                AND (a.fechaFin IS NULL OR a.fechaFin >= :fecha)
          )
        """)
    List<Usuario> buscarCompaneros(
            LocalDate fecha, Long grupoId, Long turnoId, Long usuarioId);

    @Query("""
        SELECT j
        FROM Jornada j
        JOIN Turno t ON t.id = j.turnoId
        LEFT JOIN Sustitucion s ON s.jornadaId = j.id
        WHERE COALESCE(s.sustitutoId, j.usuarioId) = :usuarioId
          AND j.fecha >= :desde
          AND NOT EXISTS (
              SELECT a.id FROM Ausencia a
              WHERE a.usuarioId = :usuarioId
                AND a.fechaInicio <= j.fecha
                AND (a.fechaFin IS NULL OR a.fechaFin >= j.fecha)
          )
        ORDER BY j.fecha, t.horaInicio
        """)
    List<Jornada> jornadasDesdeSinAusencias(Long usuarioId, LocalDate desde);
}
