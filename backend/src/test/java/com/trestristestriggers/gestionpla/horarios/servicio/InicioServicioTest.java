package com.trestristestriggers.gestionpla.horarios.servicio;

import com.trestristestriggers.gestionpla.horarios.dto.InicioDto;
import com.trestristestriggers.gestionpla.horarios.modelo.Jornada;
import com.trestristestriggers.gestionpla.horarios.modelo.Turno;
import com.trestristestriggers.gestionpla.horarios.repositorio.JornadaRepository;
import com.trestristestriggers.gestionpla.horarios.repositorio.TrasladoRepository;
import com.trestristestriggers.gestionpla.horarios.repositorio.TurnoRepository;
import com.trestristestriggers.gestionpla.usuarios.modelo.Grupo;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.repositorio.GrupoRepository;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import static org.mockito.Mockito.mock;

class InicioServicioTest {

    @Test
    void reconoceTurnoDeNocheDelDiaAnterior() {
        JornadaRepository jornadas = mock(JornadaRepository.class);
        TurnoRepository turnos = mock(TurnoRepository.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        GrupoRepository grupos = mock(GrupoRepository.class);
        TrasladoRepository traslados = mock(TrasladoRepository.class);

        Clock reloj = Clock.fixed(
                Instant.parse("2027-01-19T01:00:00Z"),
                ZoneId.of("Europe/Madrid")
        );

        InicioServicio servicio = new InicioServicio(
                jornadas, turnos, usuarios, grupos, traslados, reloj
        );

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        Grupo grupo = new Grupo();
        grupo.setId(5L);
        grupo.setNombre("Grupo 1");

        Turno noche = new Turno();
        noche.setId(3L);
        noche.setNombre("Noche");
        noche.setHoraInicio(LocalTime.of(21, 50));
        noche.setHoraFin(LocalTime.of(6, 10));

        Jornada jornada = new Jornada();
        jornada.setId(100L);
        jornada.setUsuarioId(1L);
        jornada.setGrupoId(5L);
        jornada.setTurnoId(3L);
        jornada.setFecha(LocalDate.of(2027, 1, 18));

        when(usuarios.findById(1L)).thenReturn(Optional.of(usuario));
        when(jornadas.jornadasDesdeSinAusencias(1L, LocalDate.of(2027, 1, 18)))
                .thenReturn(List.of(jornada));
        when(turnos.findById(3L)).thenReturn(Optional.of(noche));
        when(grupos.findById(5L)).thenReturn(Optional.of(grupo));

        InicioDto resultado = servicio.obtenerInicio(1L);

        assertEquals(100L, resultado.jornadaActual().id());
        assertEquals(LocalDate.of(2027, 1, 18), resultado.jornadaActual().fecha());
        assertNull(resultado.proximaJornada());
    }
}