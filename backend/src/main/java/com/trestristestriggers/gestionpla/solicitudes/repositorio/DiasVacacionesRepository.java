package com.trestristestriggers.gestionpla.solicitudes.repositorio;

import com.trestristestriggers.gestionpla.solicitudes.modelo.DiasVacaciones;
import com.trestristestriggers.gestionpla.solicitudes.modelo.DiasVacacionesId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiasVacacionesRepository extends JpaRepository<DiasVacaciones, DiasVacacionesId> {
}
