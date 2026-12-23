package com.trestristestriggers.gestionpla.usuarios.repositorio;

import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNip(String nip);
    @Query(value = "SELECT foto IS NOT NULL FROM usuario WHERE id = :id", nativeQuery = true)
    Optional<Boolean> tieneFoto(@Param("id") Long id);

    @Query(value = "SELECT foto FROM usuario WHERE id = :id", nativeQuery = true)
    Optional<byte[]> buscarFoto(@Param("id") Long id);

    @Modifying
    @Query(value = "UPDATE usuario SET foto = :foto WHERE id = :id", nativeQuery = true)
    int guardarFoto(@Param("id") Long id, @Param("foto") byte[] foto);
    
}
