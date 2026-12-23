package com.trestristestriggers.gestionpla.usuarios.servicio;

import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.usuarios.modelo.Rango;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.repositorio.GrupoRepository;
import com.trestristestriggers.gestionpla.usuarios.repositorio.SesionRepository;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;
import com.trestristestriggers.gestionpla.usuarios.seguridad.UsuarioActual;
import java.time.Clock;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AutenticacionServicioTest {

    @Test
    void compruebaRangosPermitidosYDenegados() {
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        Usuario usuario = new Usuario();
        usuario.setRango(Rango.AGENTE);
        when(usuarios.findById(1L)).thenReturn(Optional.of(usuario));

        AutenticacionServicio servicio = new AutenticacionServicio(
                usuarios,
                mock(SesionRepository.class),
                mock(BCryptPasswordEncoder.class),
                Clock.systemUTC(),
                mock(GrupoRepository.class)
        );
        UsuarioActual actual = new UsuarioActual(1L, 2L);

        assertDoesNotThrow(() ->
                servicio.comprobarRangos(actual, new Rango[]{Rango.AGENTE})
        );

        ApiException error = assertThrows(ApiException.class, () ->
                servicio.comprobarRangos(actual, new Rango[]{Rango.INSPECTOR})
        );
        assertEquals("SIN_PERMISO", error.getCodigo());
    }
}