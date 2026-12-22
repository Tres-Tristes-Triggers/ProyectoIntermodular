package com.trestristestriggers.gestionpla.usuarios.repositorio;

import com.trestristestriggers.gestionpla.usuarios.modelo.Sesion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionRepository extends JpaRepository<Sesion, Long> {

    Optional<Sesion> findByTokenHash(String tokenHash);
}
