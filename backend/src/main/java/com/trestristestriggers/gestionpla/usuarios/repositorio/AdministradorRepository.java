package com.trestristestriggers.gestionpla.usuarios.repositorio;

import com.trestristestriggers.gestionpla.usuarios.modelo.Administrador;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministradorRepository extends JpaRepository<Administrador, Long> {

    Optional<Administrador> findByNombreUsuario(String nombreUsuario);
}
