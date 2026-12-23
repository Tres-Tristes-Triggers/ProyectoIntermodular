package com.trestristestriggers.gestionpla.bandejas.controlador;

import com.trestristestriggers.gestionpla.bandejas.dto.EtiquetaDTO;
import com.trestristestriggers.gestionpla.bandejas.servicio.EtiquetaServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/etiquetas")
@RequiredArgsConstructor
public class EtiquetaControlador {
    private final EtiquetaServicio etiquetaServicio;

    @GetMapping
    public ResponseEntity<List<EtiquetaDTO>> findAll() {
        return ResponseEntity.ok(etiquetaServicio.findAll());
    }
}

