package com.trestristestriggers.gestionpla.bandejas.servicio;
import com.trestristestriggers.gestionpla.bandejas.dto.EtiquetaDTO;
import com.trestristestriggers.gestionpla.bandejas.modelo.Etiqueta;
import com.trestristestriggers.gestionpla.bandejas.repositorio.EtiquetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EtiquetaServicio {
    private final EtiquetaRepository etiquetaRepository;

    private EtiquetaDTO mapToDTO(Etiqueta e) {
        return new EtiquetaDTO(e.getId(), e.getNombre());
    }

    @Transactional(readOnly = true)
    public List<EtiquetaDTO> findAll() {
        return etiquetaRepository.findAllByOrderByNombre().stream().map(this::mapToDTO).toList();
    }
}
