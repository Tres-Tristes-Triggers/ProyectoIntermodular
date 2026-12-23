package com.trestristestriggers.gestionpla.usuarios.controlador;


import com.trestristestriggers.gestionpla.usuarios.dto.GrupoResponseDTO;
import com.trestristestriggers.gestionpla.usuarios.servicio.GrupoServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/grupos")
@RequiredArgsConstructor
public class GrupoControlador {
    private final GrupoServicio grupoServicio;

    @GetMapping
    public ResponseEntity<List<GrupoResponseDTO>> findAll() {
        return ResponseEntity.ok(grupoServicio.findAll());
    }
}
