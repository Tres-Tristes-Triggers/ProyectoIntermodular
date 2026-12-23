package com.trestristestriggers.gestionpla.bandejas.servicio;

import com.trestristestriggers.gestionpla.bandejas.dto.PublicacionCreateDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PublicacionDetalleDTO;
import com.trestristestriggers.gestionpla.bandejas.modelo.Publicacion;
import com.trestristestriggers.gestionpla.bandejas.repositorio.AdjuntoRepository;
import com.trestristestriggers.gestionpla.bandejas.repositorio.EtiquetaRepository;
import com.trestristestriggers.gestionpla.bandejas.repositorio.PublicacionRepository;
import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.horarios.repositorio.TrasladoRepository;
import com.trestristestriggers.gestionpla.usuarios.modelo.Grupo;
import com.trestristestriggers.gestionpla.usuarios.modelo.Rango;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.repositorio.GrupoRepository;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PublicacionServicioTest {

    private final PublicacionRepository publicacionRepository = mock(PublicacionRepository.class);
    private final EtiquetaRepository etiquetaRepository = mock(EtiquetaRepository.class);
    private final AdjuntoRepository adjuntoRepository = mock(AdjuntoRepository.class);
    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final GrupoRepository grupoRepository = mock(GrupoRepository.class);
    private final TrasladoRepository trasladoRepository = mock(TrasladoRepository.class);
    private final Clock reloj = Clock.fixed(Instant.parse("2027-01-04T08:00:00Z"), ZoneId.of("Europe/Madrid"));

    private final PublicacionServicio servicio = new PublicacionServicio(
            publicacionRepository, etiquetaRepository, adjuntoRepository,
            usuarioRepository, grupoRepository, trasladoRepository, reloj
    );

    private Grupo grupo(boolean activo) {
        Grupo grupo = new Grupo();
        grupo.setId(5L);
        grupo.setNombre("Grupo 1");
        grupo.setActivo(activo);
        return grupo;
    }

    private void compruebaError(String codigo, PublicacionCreateDTO dto) {
        ApiException error = assertThrows(ApiException.class, () -> servicio.create(1L, dto));

        assertEquals(codigo, error.getCodigo());
        verify(publicacionRepository, never()).save(any());
    }

    @Test
    void publicaConElAutorYLaFechaDelServidor() {
        Usuario autor = new Usuario();
        autor.setNip("90003");
        autor.setRango(Rango.INSPECTOR);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(autor));
        when(grupoRepository.findAllById(Set.of(5L))).thenReturn(List.of(grupo(true)));
        when(publicacionRepository.save(any(Publicacion.class))).thenAnswer(llamada -> llamada.getArgument(0));

        PublicacionDetalleDTO detalle = servicio.create(1L, new PublicacionCreateDTO("Título", "Texto", null, Set.of(5L)));

        assertEquals("90003", detalle.autor().nip());
        assertEquals("inspector", detalle.autor().rango());
        assertEquals("2027-01-04T09:00+01:00", detalle.publicadaEn().toString());
        assertEquals("Grupo 1", detalle.grupos().getFirst().nombre());
    }

    @Test
    void noPublicaSinTexto() {
        compruebaError("SIN_CONTENIDO", new PublicacionCreateDTO("Título", " ", null, null));
    }

    @Test
    void noPublicaConUnaEtiquetaQueNoExiste() {
        compruebaError("DATOS_INVALIDOS", new PublicacionCreateDTO("Título", "Texto", 99L, null));
    }

    @Test
    void noPublicaParaUnGrupoQueNoExiste() {
        compruebaError("DATOS_INVALIDOS", new PublicacionCreateDTO("Título", "Texto", null, Set.of(99L)));
    }

    @Test
    void noPublicaParaUnGrupoDesactivado() {
        when(grupoRepository.findAllById(Set.of(5L))).thenReturn(List.of(grupo(false)));

        compruebaError("GRUPO_INACTIVO", new PublicacionCreateDTO("Título", "Texto", null, Set.of(5L)));
    }

    @Test
    void noEncuentraUnaPublicacionQueNoPuedeVer() {
        when(trasladoRepository.grupoActivo(any(), any())).thenReturn(Optional.of(7L));
        when(publicacionRepository.findVisibleById(2L, 1L, 7L)).thenReturn(Optional.empty());

        ApiException error = assertThrows(ApiException.class, () -> servicio.findById(2L, 1L));

        assertEquals("NO_ENCONTRADO", error.getCodigo());
    }
}
