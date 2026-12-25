package com.trestristestriggers.gestionpla.horarios.repositorio;

import com.trestristestriggers.gestionpla.horarios.modelo.Patron;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatronRepository extends JpaRepository<Patron, Long> {

    Optional<Patron> findByGrupoId(Long grupoId);
}
