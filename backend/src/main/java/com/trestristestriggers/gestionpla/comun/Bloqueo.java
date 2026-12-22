package com.trestristestriggers.gestionpla.comun;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pone en fila las operaciones que cambian solicitudes, jornadas, grupos o funciones (DP-007).
 * Sin él, dos peticiones a la vez comprobarían las reglas con los mismos datos y se guardarían las dos.
 */
@Component
@RequiredArgsConstructor
public class Bloqueo {

    private final JdbcTemplate jdbc;

    /**
     * Primera línea del método {@code @Transactional} que escribe. Espera a que termine quien lo tenga
     * y se suelta solo al acabar la transacción. Lee los datos después de llamarlo, nunca antes.
     *
     * <p>MANDATORY: sin una transacción abierta lanza un error, porque el bloqueo se soltaría al momento
     * y no protegería nada.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void bloquear() {
        jdbc.execute("SELECT pg_advisory_xact_lock(7)");
    }
}
