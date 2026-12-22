package com.trestristestriggers.gestionpla.bandejas.repositorio;

import com.trestristestriggers.gestionpla.bandejas.modelo.Publicacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PublicacionRepository extends JpaRepository<Publicacion, Long> {
}
