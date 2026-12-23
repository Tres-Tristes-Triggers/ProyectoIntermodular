package com.trestristestriggers.gestionpla.horarios.servicio;

import com.trestristestriggers.gestionpla.horarios.dto.InicioDto;
import com.trestristestriggers.gestionpla.horarios.dto.JornadaInicioDto;
import com.trestristestriggers.gestionpla.horarios.dto.TurnoDto;
import com.trestristestriggers.gestionpla.horarios.dto.UsuarioResumenDto;
import com.trestristestriggers.gestionpla.horarios.repositorio.JornadaRepository;
import com.trestristestriggers.gestionpla.horarios.repositorio.TrasladoRepository;
import com.trestristestriggers.gestionpla.horarios.repositorio.TurnoRepository;
import com.trestristestriggers.gestionpla.usuarios.dto.GrupoDto;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.repositorio.GrupoRepository;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import com.trestristestriggers.gestionpla.horarios.modelo.Jornada;
import com.trestristestriggers.gestionpla.horarios.modelo.Turno;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.trestristestriggers.gestionpla.comun.error.ApiException;
import java.util.List;

@Service
public class InicioServicio {

    private final JornadaRepository jornadas;
    private final TurnoRepository turnos;
    private final Clock reloj;
    private final UsuarioRepository usuarios;
    private final GrupoRepository grupos;
    private final TrasladoRepository traslados;

    public InicioServicio(JornadaRepository jornadas, TurnoRepository turnos, UsuarioRepository usuarios, GrupoRepository grupos, TrasladoRepository traslados, Clock reloj) {
        this.jornadas = jornadas;
        this.turnos = turnos;
        this.usuarios = usuarios;
        this.grupos = grupos;
        this.traslados = traslados;
        this.reloj = reloj;
    }

    private boolean estaEnCurso(Jornada jornada, Turno turno, Instant ahora){
        LocalDate fechaFin = jornada.getFecha();

        if (turno.getHoraFin().isBefore(turno.getHoraInicio())) {
            fechaFin = fechaFin.plusDays(1);
        }

        Instant inicio = jornada.getFecha().atTime(turno.getHoraInicio())
                .atZone(reloj.getZone()).toInstant();

        Instant fin = fechaFin.atTime(turno.getHoraFin())
                .atZone(reloj.getZone()).toInstant();

        return !ahora.isBefore(inicio) && ahora.isBefore(fin);
    }

    private boolean empiezaDespues(Jornada jornada, Turno turno, Instant ahora) {
        Instant inicio = jornada.getFecha().atTime(turno.getHoraInicio())
                .atZone(reloj.getZone()).toInstant();

        return inicio.isAfter(ahora);
    }

    private record JornadaConTurno(Jornada jornada, Turno turno) {
    }

    private record JornadasInicio(
            JornadaConTurno actual,
            JornadaConTurno proxima
    ) {
    }

    private JornadasInicio buscarJornadas(Long usuarioId, Instant ahora) {
        LocalDate ayer = LocalDate.ofInstant(ahora, reloj.getZone()).minusDays(1);
        JornadaConTurno actual = null;
        JornadaConTurno proxima = null;

        for (Jornada jornada : jornadas.jornadasDesdeSinAusencias(usuarioId, ayer)) {
            Turno turno = turnos.findById(jornada.getTurnoId())
                    .orElseThrow(() -> new IllegalStateException("Turno no encontrado"));

            if (actual == null && estaEnCurso(jornada, turno, ahora)) {
                actual = new JornadaConTurno(jornada, turno);
            }

            if (empiezaDespues(jornada, turno, ahora)) {
                proxima = new JornadaConTurno(jornada, turno);
                break;
            }
        }

        return new JornadasInicio(actual, proxima);
    }

    private UsuarioResumenDto crearResumen(Usuario usuario) {
        return new UsuarioResumenDto(
                usuario.getId(),
                usuario.getNip(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getRango().valor(),
                usuario.getFuncion() == null ? null : usuario.getFuncion().valor()
        );
    }

    private GrupoDto obtenerGrupo(Long grupoId) {
        if (grupoId == null) {
            return null;
        }

        return grupos.findById(grupoId)
                .map(grupo -> new GrupoDto(grupo.getId(), grupo.getNombre()))
                .orElseThrow(() -> new IllegalStateException("Grupo no encontrado"));
    }

    private JornadaInicioDto crearJornadaDto(JornadaConTurno datos, Long usuarioId) {
        if (datos == null) {
            return null;
        }

        Jornada jornada = datos.jornada();
        Turno turno = datos.turno();
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm");

        String origen;
        if (!jornada.getUsuarioId().equals(usuarioId)) {
            origen = "cambio";
        } else if (jornada.getTrasladoId() != null) {
            origen = "traslado";
        } else if (jornada.getAsignadaPorId() != null) {
            origen = "cobertura";
        } else {
            origen = "planificada";
        }

        return new JornadaInicioDto(
                jornada.getId(),
                jornada.getFecha(),
                new TurnoDto(
                        turno.getId(),
                        turno.getNombre(),
                        turno.getHoraInicio().format(formato),
                        turno.getHoraFin().format(formato)
                ),
                obtenerGrupo(jornada.getGrupoId()),
                origen
        );
    }

    public InicioDto obtenerInicio(Long usuarioId) {
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(ApiException::noAutenticado);

        Instant ahora = Instant.now(reloj);
        LocalDate hoy = LocalDate.ofInstant(ahora, reloj.getZone());
        Long grupoActivoId = traslados.grupoActivo(usuarioId, hoy).orElse(null);
        JornadasInicio resultado = buscarJornadas(usuarioId, ahora);

        JornadaConTurno referencia = resultado.actual() != null
                ? resultado.actual()
                : resultado.proxima();

        List<UsuarioResumenDto> companeros = referencia == null
                ? List.of()
                : jornadas.buscarCompaneros(
                referencia.jornada().getFecha(),
                referencia.jornada().getGrupoId(),
                referencia.jornada().getTurnoId(),
                usuarioId
        ).stream().map(this::crearResumen).toList();

        return new InicioDto(
                crearResumen(usuario),
                obtenerGrupo(grupoActivoId),
                crearJornadaDto(resultado.actual(), usuarioId),
                crearJornadaDto(resultado.proxima(), usuarioId),
                companeros
        );
    }
}
