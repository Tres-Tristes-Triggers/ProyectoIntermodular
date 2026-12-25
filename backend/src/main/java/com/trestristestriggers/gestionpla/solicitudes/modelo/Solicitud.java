package com.trestristestriggers.gestionpla.solicitudes.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Tabla solicitud. Petición de cambio de turno, vacaciones, día libre, permiso o baja médica con su
 * recorrido de estados. Los 31 CHECK de la tabla rechazan combinaciones incoherentes. NO añadas
 * setters sueltos para el recorrido: cada transición (aceptar, primera revisión, revisión final,
 * cancelar, anular) debe rellenar sus columnas a la vez en un método propio, que añadirán las issues
 * de solicitudes. Por ahora solo hay getters y setters generados.
 */
@Entity
@Table(name = "solicitud")
@Getter
@Setter
@NoArgsConstructor
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Convert(converter = TipoSolicitudConverter.class)
    @Column(name = "tipo", nullable = false, updatable = false)
    private TipoSolicitud tipo;

    @Column(name = "tipo_permiso_id", updatable = false)
    private Long tipoPermisoId;

    @Column(name = "solicitante_id", nullable = false, updatable = false)
    private Long solicitanteId;

    @Column(name = "companero_id", updatable = false)
    private Long companeroId;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(name = "justificacion", updatable = false)
    private String justificacion;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn = Instant.now();

    @Convert(converter = EstadoSolicitudConverter.class)
    @Column(name = "estado", nullable = false)
    private EstadoSolicitud estado;

    @Column(name = "companero_acepta")
    private Boolean companeroAcepta;

    @Column(name = "companero_respondio_en")
    private Instant companeroRespondioEn;

    @Column(name = "primer_revisor_id")
    private Long primerRevisorId;

    @Column(name = "primera_revision_en")
    private Instant primeraRevisionEn;

    @Column(name = "revisor_final_id")
    private Long revisorFinalId;

    @Column(name = "revision_final_en")
    private Instant revisionFinalEn;

    @Column(name = "motivo_rechazo")
    private String motivoRechazo;

    @Column(name = "cerrada_por_id")
    private Long cerradaPorId;

    @Column(name = "cerrada_en")
    private Instant cerradaEn;

    public void cancelar(Long usuarioId, Instant momento) {
        estado = EstadoSolicitud.CANCELADA;
        cerradaPorId = usuarioId;
        cerradaEn = momento;
    }
}
