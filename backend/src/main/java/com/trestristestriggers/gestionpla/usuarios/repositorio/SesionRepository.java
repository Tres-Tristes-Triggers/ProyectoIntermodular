package com.trestristestriggers.gestionpla.usuarios.repositorio;

import com.trestristestriggers.gestionpla.usuarios.modelo.Sesion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;

public interface SesionRepository extends JpaRepository<Sesion, Long> {

    Optional<Sesion> findByTokenHash(String tokenHash);

    void deleteByUsuarioIdAndCaducaEnLessThanEqual(Long usuarioId, Instant fecha);
    void deleteByUsuarioIdAndIdNot(Long usuarioId, Long sesionId);
}
