package com.trestristestriggers.gestionpla.horarios.repositorio;

import com.trestristestriggers.gestionpla.horarios.modelo.Ausencia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AusenciaRepository extends JpaRepository<Ausencia, Long> {
}
