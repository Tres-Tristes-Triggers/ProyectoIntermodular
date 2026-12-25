package com.trestristestriggers.gestionpla.solicitudes.servicio;

import com.trestristestriggers.gestionpla.comun.Bloqueo;
import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.horarios.dto.UsuarioResumenDto;
import com.trestristestriggers.gestionpla.horarios.modelo.Jornada;
import com.trestristestriggers.gestionpla.horarios.modelo.Turno;
import com.trestristestriggers.gestionpla.horarios.repositorio.JornadaRepository;
import com.trestristestriggers.gestionpla.horarios.repositorio.PatronRepository;
import com.trestristestriggers.gestionpla.horarios.repositorio.TurnoRepository;
import com.trestristestriggers.gestionpla.solicitudes.dto.AdjuntoSolicitudDTO;
import com.trestristestriggers.gestionpla.solicitudes.dto.SolicitudCreateDTO;
import com.trestristestriggers.gestionpla.solicitudes.dto.SolicitudDTO;
import com.trestristestriggers.gestionpla.solicitudes.dto.TipoPermisoDTO;
import com.trestristestriggers.gestionpla.solicitudes.modelo.EstadoSolicitud;
import com.trestristestriggers.gestionpla.solicitudes.modelo.Solicitud;
import com.trestristestriggers.gestionpla.solicitudes.modelo.TipoSolicitud;
import com.trestristestriggers.gestionpla.solicitudes.repositorio.AdjuntoSolicitudRepository;
import com.trestristestriggers.gestionpla.solicitudes.repositorio.SolicitudRepository;
import com.trestristestriggers.gestionpla.solicitudes.repositorio.TipoPermisoRepository;
import com.trestristestriggers.gestionpla.usuarios.modelo.Funcion;
import com.trestristestriggers.gestionpla.usuarios.modelo.Rango;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SolicitudServicio {

    private static final Set<EstadoSolicitud> PENDIENTES = Set.of(EstadoSolicitud.ESPERA_COMPANERO,
            EstadoSolicitud.PRIMERA_REVISION, EstadoSolicitud.REVISION_FINAL);

    private static final Set<EstadoSolicitud> VIVAS = Set.of(EstadoSolicitud.ESPERA_COMPANERO,
            EstadoSolicitud.PRIMERA_REVISION, EstadoSolicitud.REVISION_FINAL, EstadoSolicitud.APROBADA);

    private final SolicitudRepository solicitudRepository;
    private final AdjuntoSolicitudRepository adjuntoSolicitudRepository;
    private final TipoPermisoRepository tipoPermisoRepository;
    private final UsuarioRepository usuarioRepository;
    private final JornadaRepository jornadaRepository;
    private final TurnoRepository turnoRepository;
    private final PatronRepository patronRepository;
    private final VacacionesServicio vacacionesServicio;
    private final Bloqueo bloqueo;
    private final Clock reloj;

    private UsuarioResumenDto mapUsuario(Long id) {
        if (id == null) {
            return null;
        }
        Usuario u = usuarioRepository.findById(id).orElseThrow();
        return new UsuarioResumenDto(u.getId(), u.getNip(), u.getNombre(), u.getApellidos(), u.getRango().valor(),
                u.getFuncion() == null ? null : u.getFuncion().valor());
    }

    private TipoPermisoDTO mapTipoPermiso(Long id) {
        if (id == null) return null;

        return tipoPermisoRepository.findById(id).map(t -> new TipoPermisoDTO(t.getId(), t.getNombre(),
                t.isEsDerecho())).orElseThrow();
    }

    private OffsetDateTime mapFecha(Instant momento) {
        return momento == null ? null : momento.atZone(reloj.getZone()).toOffsetDateTime();
    }

    // El compañero de un cambio no ve los adjuntos: pueden ser datos sensibles.
    private List<AdjuntoSolicitudDTO> mapAdjuntos(Solicitud s, Long usuarioId) {
        return s.getSolicitanteId().equals(usuarioId) ? adjuntoSolicitudRepository.findAllSinContenido(s.getId()) :
                List.of();
    }

    private SolicitudDTO mapToDTO(Solicitud s, Long usuarioId) {

        return new SolicitudDTO(s.getId(), s.getTipo().valor(), s.getEstado().valor(),
                mapUsuario(s.getSolicitanteId()), mapUsuario(s.getCompaneroId()),
                mapTipoPermiso(s.getTipoPermisoId()), s.getFechaInicio(), s.getFechaFin(), s.getJustificacion(),
                mapFecha(s.getCreadaEn()), s.getCompaneroAcepta(), mapFecha(s.getCompaneroRespondioEn()),
                mapUsuario(s.getPrimerRevisorId()), mapFecha(s.getPrimeraRevisionEn()),
                mapUsuario(s.getRevisorFinalId()), mapFecha(s.getRevisionFinalEn()), s.getMotivoRechazo(),
                mapUsuario(s.getCerradaPorId()), mapFecha(s.getCerradaEn()), mapAdjuntos(s, usuarioId));
    }

    private EstadoSolicitud buscarEstado(String valor) {
        return Arrays.stream(EstadoSolicitud.values()).filter(e -> e.valor().equals(valor)).findFirst()
                .orElseThrow(() -> ApiException.datosInvalidos("Ese estado no existe"));
    }

    @Transactional(readOnly = true)
    public List<SolicitudDTO> findAllMias(Long usuarioId, String estado) {
        EstadoSolicitud buscado = estado == null ? null : buscarEstado(estado);

        return solicitudRepository.findAllMias(usuarioId)
                .stream()
                .filter(s -> buscado == null || s.getEstado() == buscado)
                .map(s -> mapToDTO(s, usuarioId))
                .toList();
    }

    private void comprobarDatos(SolicitudCreateDTO dto) {
        if (dto.tipo() != TipoSolicitud.VACACIONES) {
            throw ApiException.datosInvalidos("Ese tipo de solicitud todavía no está disponible");
        }
        if (dto.tipoPermisoId() != null || dto.companeroId() != null || dto.justificacion() != null) {
            throw ApiException.datosInvalidos("Hay datos que no son de unas vacaciones");
        }
        if (dto.fechaFin() == null || dto.fechaFin().isBefore(dto.fechaInicio())) {
            throw ApiException.datosInvalidos("La fecha de fin falta o es anterior a la de inicio");
        }
        if (dto.fechaInicio().isBefore(LocalDate.now(reloj))) {
            throw ApiException.datosInvalidos("La fecha de inicio ya ha pasado");
        }
    }

    private boolean cuadranteGenerado(Usuario usuario, LocalDate hasta) {
        return usuario.getGrupoId() != null && patronRepository.findByGrupoId(usuario.getGrupoId())
                .filter(p -> p.getGeneradoHasta() != null && !p.getGeneradoHasta().isBefore(hasta))
                .isPresent();
    }

    private boolean haEmpezado(Jornada jornada) {
        Turno turno = turnoRepository.findById(jornada.getTurnoId()).orElseThrow();
        Instant inicio = jornada.getFecha().atTime(turno.getHoraInicio()).atZone(reloj.getZone()).toInstant();
        return !inicio.isAfter(Instant.now(reloj));
    }

    private void comprobarVacaciones(Usuario usuario, LocalDate desde, LocalDate hasta) {
        if (!cuadranteGenerado(usuario, hasta)) {
            throw ApiException.conflicto("CUADRANTE_NO_GENERADO", "Aún no hay cuadrante para esas fechas");
        }

        List<Jornada> jornadas = jornadaRepository.jornadasQueHace(usuario.getId(), desde, hasta);
        if (jornadas.isEmpty()) {
            throw ApiException.conflicto("SIN_JORNADA", "Esos días ya libras");
        }
        if (haEmpezado(jornadas.getFirst())) {
            throw ApiException.conflicto("JORNADA_EMPEZADA", "El primer turno de esos días ya ha empezado");
        }
        if (solicitudRepository.existsSolape(usuario.getId(), desde, hasta, VIVAS)) {
            throw ApiException.conflicto("SOLAPE", "Ya tienes otra solicitud esos días");
        }

        vacacionesServicio.comprobarSaldo(
                usuario.getId(), jornadas.stream().map(Jornada::getFecha).collect(Collectors.toSet()));

    }

    private EstadoSolicitud estadoInicial(Usuario usuario) {
        boolean tienePrimeraRevision = usuario.getRango() == Rango.AGENTE && usuario.getFuncion() != Funcion.OFICIAL;
        return tienePrimeraRevision ? EstadoSolicitud.PRIMERA_REVISION : EstadoSolicitud.REVISION_FINAL;
    }

    @Transactional
    public SolicitudDTO create(Long usuarioId, SolicitudCreateDTO dto) {
        bloqueo.bloquear();
        comprobarDatos(dto);

        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(ApiException::noAutenticado);
        comprobarVacaciones(usuario, dto.fechaInicio(), dto.fechaFin());

        Solicitud solicitud = new Solicitud();
        solicitud.setTipo(dto.tipo());
        solicitud.setSolicitanteId(usuarioId);
        solicitud.setFechaInicio(dto.fechaInicio());
        solicitud.setFechaFin(dto.fechaFin());
        solicitud.setCreadaEn(Instant.now(reloj));
        solicitud.setEstado(estadoInicial(usuario));

        return mapToDTO(solicitudRepository.save(solicitud), usuarioId);
    }

    private boolean puedeVerla(Solicitud s, Long usuarioId) {
        Rango rango = usuarioRepository.findById(usuarioId).orElseThrow(ApiException::noAutenticado).getRango();
        return usuarioId.equals(s.getCompaneroId())
                || usuarioId.equals(s.getPrimerRevisorId())
                || rango == Rango.INSPECTOR
                || rango == Rango.INTENDENTE;
    }

    @Transactional
    public SolicitudDTO cancelar(Long id, Long usuarioId) {
        bloqueo.bloquear();
        Solicitud solicitud = solicitudRepository.findById(id).orElseThrow(ApiException::noEncontrado);

        if (!solicitud.getSolicitanteId().equals(usuarioId)) {
            throw puedeVerla(solicitud, usuarioId) ? ApiException.sinPermiso() : ApiException.noEncontrado();
        }
        if (!PENDIENTES.contains(solicitud.getEstado())) {
            throw ApiException.conflicto("ESTADO_NO_VALIDO", "Esta solicitud ya no se puede cancelar");
        }

        solicitud.cancelar(usuarioId, Instant.now(reloj));
        return mapToDTO(solicitud, usuarioId);
    }
}































