package com.trestristestriggers.gestionpla.horarios.repositorio;

import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import com.trestristestriggers.gestionpla.horarios.modelo.Jornada;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@EnabledIfEnvironmentVariable(
        named = "PRUEBAS_DATOS_FICTICIOS",
        matches = "true"
)
class JornadaRepositoryDatosFicticiosTest {

    @Autowired
    private JornadaRepository jornadas;

    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void incluyeAlSustitutoEnElGrupoDeTraslado() {
        LocalDate fecha = LocalDate.of(2027, 1, 4);
        Usuario consultante = usuarios.findByNip("10003").orElseThrow();

        Jornada referencia = jornadas.jornadasQueHace(
                consultante.getId(), fecha, fecha
        ).getFirst();

        List<String> nips = jornadas.buscarCompaneros(
                fecha,
                referencia.getGrupoId(),
                referencia.getTurnoId(),
                consultante.getId()
        ).stream().map(Usuario::getNip).toList();

        assertTrue(nips.contains("10007"));
        assertFalse(nips.contains("10020"));
        assertFalse(nips.contains("10003"));
    }

    @Test
    void excluyeALosCompanerosAusentes() {
        LocalDate fecha = LocalDate.of(2027, 2, 1);
        Usuario consultante = usuarios.findByNip("10004").orElseThrow();

        Jornada referencia = jornadas.jornadasQueHace(
                consultante.getId(), fecha, fecha
        ).getFirst();

        List<String> nips = jornadas.buscarCompaneros(
                fecha,
                referencia.getGrupoId(),
                referencia.getTurnoId(),
                consultante.getId()
        ).stream().map(Usuario::getNip).toList();

        assertFalse(nips.contains("10001"));
        assertFalse(nips.contains("10003"));
        assertTrue(nips.contains("10005"));
    }
}