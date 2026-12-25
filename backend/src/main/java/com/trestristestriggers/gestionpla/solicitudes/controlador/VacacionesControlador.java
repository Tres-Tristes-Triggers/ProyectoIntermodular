package com.trestristestriggers.gestionpla.solicitudes.controlador;

import com.trestristestriggers.gestionpla.solicitudes.dto.SaldoVacacionesDTO;
import com.trestristestriggers.gestionpla.solicitudes.servicio.VacacionesServicio;
import com.trestristestriggers.gestionpla.usuarios.seguridad.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vacaciones")
@RequiredArgsConstructor
public class VacacionesControlador {

    private final VacacionesServicio vacacionesServicio;

    @GetMapping("/{anio}")
    public ResponseEntity<SaldoVacacionesDTO> findSaldo (UsuarioActual actual, @PathVariable int anio) {
        return ResponseEntity.ok(vacacionesServicio.findSaldo(actual.usuarioId(), anio));
    }

}
