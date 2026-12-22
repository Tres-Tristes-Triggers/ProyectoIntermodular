package com.trestristestriggers.gestionpla.solicitudes.repositorio;

import com.trestristestriggers.gestionpla.solicitudes.modelo.Solicitud;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {
}
