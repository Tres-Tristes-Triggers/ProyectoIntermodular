package com.trestristestriggers.gestionpla.solicitudes.servicio;

import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.horarios.modelo.Jornada;
import com.trestristestriggers.gestionpla.horarios.repositorio.JornadaRepository;
import com.trestristestriggers.gestionpla.solicitudes.dto.SaldoVacacionesDTO;
import com.trestristestriggers.gestionpla.solicitudes.modelo.DiasVacaciones;
import com.trestristestriggers.gestionpla.solicitudes.modelo.DiasVacacionesId;
import com.trestristestriggers.gestionpla.solicitudes.modelo.EstadoSolicitud;
import com.trestristestriggers.gestionpla.solicitudes.modelo.TipoSolicitud;
import com.trestristestriggers.gestionpla.solicitudes.repositorio.DiasVacacionesRepository;
import com.trestristestriggers.gestionpla.solicitudes.repositorio.SolicitudRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Month;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Service
@RequiredArgsConstructor
public class VacacionesServicio {

    private static final int DIAS_POR_DEFECTO = 22;
    private static final List<EstadoSolicitud> APROBADAS = List.of(EstadoSolicitud.APROBADA);

    private static final List<EstadoSolicitud> PENDIENTES = List.of(EstadoSolicitud.PRIMERA_REVISION,
            EstadoSolicitud.REVISION_FINAL);

    private final SolicitudRepository solicitudRepository;
    private final DiasVacacionesRepository diasVacacionesRepository;
    private final JornadaRepository jornadaRepository;

    private int total(Long usuarioId, int anio) {
        return diasVacacionesRepository.findById(new DiasVacacionesId(usuarioId, anio))
                .map(DiasVacaciones::getDias)
                .orElse(DIAS_POR_DEFECTO);
    }

    // Fechas en que trabajaría dentro de sus vacaciones.
    private Set<LocalDate> fechasDeVacaciones(Long usuarioId, List<EstadoSolicitud> estados) {
        Set<LocalDate> fechas = new TreeSet<>();
        solicitudRepository.findAllBySolicitanteIdAndTipoAndEstadoIn(usuarioId, TipoSolicitud.VACACIONES, estados)
                .forEach(
                        s -> jornadaRepository.jornadasQueHace(usuarioId, s.getFechaInicio(), s.getFechaFin())
                                .stream()
                                .map(
                                        Jornada::getFecha)
                                .forEach(fechas::add)
                );
        return fechas;
    }

    // De qué año gasta cada fecha: en enero, primero del anterior si le sobraron días.
    private Map<LocalDate, Integer> repartir(Long usuarioId, Set<LocalDate> fechas) {
        Map<LocalDate, Integer> anioDeCadaFecha = new HashMap<>();
        Map<Integer, Integer> usados = new HashMap<>();

        for (LocalDate fecha : new TreeSet<>(fechas)) {
            int anterior = fecha.getYear() - 1;
            boolean gastaDelAnterior = fecha.getMonth() == Month.JANUARY
                    && usados.getOrDefault(anterior, 0) < total(usuarioId, anterior);

            int anio = gastaDelAnterior ? anterior : fecha.getYear();
            usados.merge(anio, 1, Integer::sum);
            anioDeCadaFecha.put(fecha, anio);
        }
        return anioDeCadaFecha;
    }

    private int contar(Set<LocalDate> fechas, Map<LocalDate, Integer> reparto, int anio) {
        return (int) fechas.stream().filter(f -> reparto.get(f) == anio).count();
    }

    @Transactional(readOnly = true)
    public SaldoVacacionesDTO findSaldo(Long usuarioId, int anio) {
        Set<LocalDate> aprobadas = fechasDeVacaciones(usuarioId, APROBADAS);
        Set<LocalDate> pendientes = fechasDeVacaciones(usuarioId, PENDIENTES);

        Set<LocalDate> todas = new TreeSet<>(aprobadas);
        todas.addAll(pendientes);
        Map<LocalDate, Integer> reparto = repartir(usuarioId, todas);

        int total = total(usuarioId, anio);
        int gastados = contar(aprobadas, reparto, anio);
        int enEspera = contar(pendientes, reparto, anio);

        return new SaldoVacacionesDTO(anio, total, gastados, enEspera, total - gastados - enEspera);
    }

    // Lanza SIN_DIAS_DISPONIBLES si, al sumar estas fechas, algún año se pasa de su total.
    @Transactional(readOnly = true)
    public void comprobarSaldo(Long usuarioId, Set<LocalDate> nuevas) {
        Set<LocalDate> todas = new TreeSet<>(nuevas);
        todas.addAll(fechasDeVacaciones(usuarioId, APROBADAS));
        todas.addAll(fechasDeVacaciones(usuarioId, PENDIENTES));
        Map<LocalDate, Integer> reparto = repartir(usuarioId, todas);

        int primerAnio = new TreeSet<>(nuevas).first().getYear();
        boolean sePasa = reparto.values().stream().distinct()
                .filter(anio -> anio >= primerAnio)
                .anyMatch(anio -> contar(todas, reparto, anio) > total(usuarioId, anio));

        if (sePasa) {
            throw ApiException.conflicto("SIN_DIAS_DISPONIBLES", "No te quedan días de vacaciones suficientes");
        }
    }

}
