package com.trestristestriggers.gestionpla.bandejas.controlador;


import com.trestristestriggers.gestionpla.bandejas.dto.PaginaDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PublicacionCreateDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PublicacionDetalleDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PublicacionResumenDTO;
import com.trestristestriggers.gestionpla.bandejas.servicio.PublicacionServicio;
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

@RestController
@RequestMapping("/api/publicaciones")
@RequiredArgsConstructor
public class PublicacionControlador {
    private final PublicacionServicio publicacionServicio;

    @GetMapping
    public ResponseEntity<PaginaDTO<PublicacionResumenDTO>> findAll(
            UsuarioActual actual,
            @RequestParam(required = false) Long etiquetaId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano
    ) {
        return ResponseEntity.ok(publicacionServicio.findAll(actual.usuarioId(), etiquetaId, pagina, tamano));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PublicacionDetalleDTO> findById(UsuarioActual actual, @PathVariable Long id) {
        return ResponseEntity.ok(publicacionServicio.findById(id, actual.usuarioId()));
    }

    @PostMapping
    public ResponseEntity<PublicacionDetalleDTO> create(
            UsuarioActual actual,
            @Valid @RequestBody PublicacionCreateDTO dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(publicacionServicio.create(actual.usuarioId(), dto));
    }
}
