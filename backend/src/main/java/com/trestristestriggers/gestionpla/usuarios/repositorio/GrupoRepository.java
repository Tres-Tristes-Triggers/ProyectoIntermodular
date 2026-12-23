package com.trestristestriggers.gestionpla.usuarios.repositorio;

import com.trestristestriggers.gestionpla.usuarios.dto.GrupoResponseDTO;
import com.trestristestriggers.gestionpla.usuarios.modelo.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    @Query("""
            SELECT new com.trestristestriggers.gestionpla.usuarios.dto.GrupoResponseDTO(
                g.id, g.nombre, g.esAdministracion, g.activo, COUNT(u))
            FROM Grupo g
            LEFT JOIN Usuario u ON u.grupoId = g.id AND u.activo = true
            GROUP BY g.id, g.nombre, g.esAdministracion, g.activo
            ORDER BY g.nombre
            """)
    List<GrupoResponseDTO> findAllConMiembros();

}
