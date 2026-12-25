package com.trestristestriggers.gestionpla.solicitudes.controlador;

import com.trestristestriggers.gestionpla.solicitudes.dto.SolicitudCreateDTO;
import com.trestristestriggers.gestionpla.solicitudes.dto.SolicitudDTO;
import com.trestristestriggers.gestionpla.solicitudes.servicio.SolicitudServicio;
import com.trestristestriggers.gestionpla.usuarios.seguridad.UsuarioActual;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
public class SolicitudControlador {

    private final SolicitudServicio solicitudServicio;

    @GetMapping("/mias")
    public ResponseEntity<List<SolicitudDTO>> findAllMias(UsuarioActual actual,
                                                          @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(solicitudServicio.findAllMias(actual.usuarioId(), estado));
    }

    @PostMapping
    public ResponseEntity<SolicitudDTO> create(UsuarioActual actual, @Valid @RequestBody SolicitudCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitudServicio.create(actual.usuarioId(), dto));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<SolicitudDTO> cancelar(UsuarioActual actual, @PathVariable Long id) {
        return  ResponseEntity.ok(solicitudServicio.cancelar(id, actual.usuarioId()));
    }
}
