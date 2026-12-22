package com.trestristestriggers.gestionpla.horarios.repositorio;

import com.trestristestriggers.gestionpla.horarios.modelo.Traslado;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TrasladoRepository extends JpaRepository<Traslado, Long> {

    /**
     * Id del grupo con el que trabaja una persona ese día: el del traslado que cubra la fecha (los dos
     * extremos incluidos) o, si no hay, el suyo. Vacío si no tiene grupo.
     *
     * <p>El grupo propio es el actual: la base no guarda los anteriores. Para saber en qué grupo trabajó
     * alguien un día pasado, mira {@code jornada.grupo_id}.
     */
    @Query("""
            SELECT COALESCE(t.grupoId, u.grupoId)
            FROM Usuario u
            LEFT JOIN Traslado t ON t.usuarioId = u.id AND :fecha BETWEEN t.fechaInicio AND t.fechaFin
            WHERE u.id = :usuarioId
            """)
    Optional<Long> grupoActivo(Long usuarioId, LocalDate fecha);
}
