package com.trestristestriggers.gestionpla.solicitudes.servicio;

import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.horarios.modelo.Jornada;
import com.trestristestriggers.gestionpla.horarios.repositorio.JornadaRepository;
import com.trestristestriggers.gestionpla.solicitudes.dto.SaldoVacacionesDTO;
import com.trestristestriggers.gestionpla.solicitudes.modelo.DiasVacaciones;
import com.trestristestriggers.gestionpla.solicitudes.modelo.DiasVacacionesId;
import com.trestristestriggers.gestionpla.solicitudes.modelo.EstadoSolicitud;
import com.trestristestriggers.gestionpla.solicitudes.modelo.Solicitud;
import com.trestristestriggers.gestionpla.solicitudes.modelo.TipoSolicitud;
import com.trestristestriggers.gestionpla.solicitudes.repositorio.DiasVacacionesRepository;
import com.trestristestriggers.gestionpla.solicitudes.repositorio.SolicitudRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VacacionesServicioTest {

    private static final LocalDate ENERO = LocalDate.of(2027, 1, 4);

    private final SolicitudRepository solicitudRepository = mock(SolicitudRepository.class);
    private final DiasVacacionesRepository diasVacacionesRepository = mock(DiasVacacionesRepository.class);
    private final JornadaRepository jornadaRepository = mock(JornadaRepository.class);

    private final VacacionesServicio servicio =
            new VacacionesServicio(solicitudRepository, diasVacacionesRepository, jornadaRepository);

    private void total(int anio, int dias) {
        DiasVacaciones fila = new DiasVacaciones();
        fila.setDias(dias);
        when(diasVacacionesRepository.findById(new DiasVacacionesId(1L, anio))).thenReturn(Optional.of(fila));
    }

    /** Unas vacaciones en las que trabajaría todos los días. */
    private void vacaciones(EstadoSolicitud estado, LocalDate desde, int dias) {
        Solicitud solicitud = new Solicitud();
        solicitud.setFechaInicio(desde);
        solicitud.setFechaFin(desde.plusDays(dias - 1));

        when(solicitudRepository.findAllBySolicitanteIdAndTipoAndEstadoIn(
                eq(1L), eq(TipoSolicitud.VACACIONES), any())).thenAnswer(llamada ->
                llamada.<List<EstadoSolicitud>>getArgument(2).contains(estado) ? List.of(solicitud) : List.of());
        when(jornadaRepository.jornadasQueHace(1L, desde, solicitud.getFechaFin()))
                .thenReturn(fechas(desde, dias).stream().sorted().map(this::jornada).toList());
    }

    private Jornada jornada(LocalDate fecha) {
        Jornada jornada = new Jornada();
        jornada.setFecha(fecha);
        return jornada;
    }

    private Set<LocalDate> fechas(LocalDate desde, int dias) {
        return desde.datesUntil(desde.plusDays(dias)).collect(Collectors.toSet());
    }

    @Test
    void sinFilaSon22Dias() {
        assertEquals(new SaldoVacacionesDTO(2027, 22, 0, 0, 22), servicio.findSaldo(1L, 2027));
    }

    @Test
    void enEneroGastaPrimeroLosQueSobraronDelAnioAnterior() {
        total(2026, 3);
        vacaciones(EstadoSolicitud.APROBADA, ENERO, 5);

        assertEquals(new SaldoVacacionesDTO(2026, 3, 3, 0, 0), servicio.findSaldo(1L, 2026));
        assertEquals(new SaldoVacacionesDTO(2027, 22, 2, 0, 20), servicio.findSaldo(1L, 2027));
    }

    @Test
    void siSobranBastantesEneroNoGastaDelAnioNuevo() {
        vacaciones(EstadoSolicitud.REVISION_FINAL, ENERO, 5);

        assertEquals(new SaldoVacacionesDTO(2026, 22, 0, 5, 17), servicio.findSaldo(1L, 2026));
        assertEquals(new SaldoVacacionesDTO(2027, 22, 0, 0, 22), servicio.findSaldo(1L, 2027));
    }

    @Test
    void unRangoQueCruzaAFebreroSeReparte() {
        total(2026, 2);
        vacaciones(EstadoSolicitud.APROBADA, LocalDate.of(2027, 1, 28), 7);

        assertEquals(2, servicio.findSaldo(1L, 2026).gastados());
        assertEquals(5, servicio.findSaldo(1L, 2027).gastados());
    }

    @Test
    void febreroNuncaGastaDelAnioAnterior() {
        vacaciones(EstadoSolicitud.APROBADA, LocalDate.of(2027, 2, 1), 7);

        assertEquals(0, servicio.findSaldo(1L, 2026).gastados());
        assertEquals(7, servicio.findSaldo(1L, 2027).gastados());
    }

    @Test
    void sumaLosDosAniosParaSaberSiQuedanDias() {
        total(2026, 3);
        total(2027, 2);

        assertDoesNotThrow(() -> servicio.comprobarSaldo(1L, fechas(ENERO, 5)));
        ApiException error = assertThrows(ApiException.class, () -> servicio.comprobarSaldo(1L, fechas(ENERO, 6)));
        assertEquals("SIN_DIAS_DISPONIBLES", error.getCodigo());
    }

    @Test
    void pedirDiciembreEmpujaLosDeEneroAlAnioNuevo() {
        total(2026, 5);
        total(2027, 0);
        vacaciones(EstadoSolicitud.APROBADA, ENERO, 5);

        ApiException error = assertThrows(ApiException.class,
                () -> servicio.comprobarSaldo(1L, Set.of(LocalDate.of(2026, 12, 28))));
        assertEquals("SIN_DIAS_DISPONIBLES", error.getCodigo());
    }
}
