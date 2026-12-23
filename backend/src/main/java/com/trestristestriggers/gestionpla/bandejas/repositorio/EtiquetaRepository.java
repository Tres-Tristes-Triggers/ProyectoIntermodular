package com.trestristestriggers.gestionpla.bandejas.repositorio;

import com.trestristestriggers.gestionpla.bandejas.modelo.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {

    List<Etiqueta> findAllByOrderByNombre();
}
