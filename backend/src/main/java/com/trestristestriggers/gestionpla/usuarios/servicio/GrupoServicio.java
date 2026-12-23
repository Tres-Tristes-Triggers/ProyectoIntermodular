package com.trestristestriggers.gestionpla.usuarios.servicio;


import com.trestristestriggers.gestionpla.usuarios.dto.GrupoResponseDTO;
import com.trestristestriggers.gestionpla.usuarios.repositorio.GrupoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GrupoServicio {
    private final GrupoRepository grupoRepository;

    @Transactional(readOnly = true)
    public List<GrupoResponseDTO> findAll() {
        return grupoRepository.findAllConMiembros();
    }
}
