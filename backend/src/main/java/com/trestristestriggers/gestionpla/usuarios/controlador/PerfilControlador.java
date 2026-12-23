package com.trestristestriggers.gestionpla.usuarios.controlador;

import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.seguridad.UsuarioActual;
import com.trestristestriggers.gestionpla.usuarios.servicio.PerfilServicio;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.print.attribute.standard.Media;

@RestController
public class PerfilControlador {

    private final PerfilServicio perfil;

    public PerfilControlador(PerfilServicio perfil) {
        this.perfil = perfil;
    }

    @GetMapping("/api/usuarios/{id}")
    public Object obtenerFicha(@PathVariable Long id, UsuarioActual actual){
        return perfil.obtenerFicha(id, actual.usuarioId());
    }

    @GetMapping(value = "/api/usuarios/{id}/foto", produces = MediaType.IMAGE_JPEG_VALUE)
    public byte[] obtenerFoto(@PathVariable Long id){
        return perfil.obtenerFoto(id);
    }

    @PutMapping(value = "/api/yo/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarFoto(UsuarioActual actual, @RequestParam("archivo") MultipartFile archivo){
        perfil.cambiarFoto(actual.usuarioId(), archivo);
    }
}
