package com.trestristestriggers.gestionpla.usuarios.seguridad;

import com.trestristestriggers.gestionpla.usuarios.modelo.Rango;
import com.trestristestriggers.gestionpla.usuarios.servicio.AutenticacionServicio;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class InterceptorRangosTest {

    static class ControladorPrueba {
        @SoloRango(Rango.AGENTE)
        public void rutaProtegida() {
        }
    }

    @Test
    void consultaElRangoAntesDePermitirLaRuta() throws Exception {
        AutenticacionServicio servicio = mock(AutenticacionServicio.class);
        InterceptorRangos interceptor = new InterceptorRangos(servicio);
        UsuarioActual actual = new UsuarioActual(1L, 2L);

        MockHttpServletRequest peticion = new MockHttpServletRequest();
        peticion.setAttribute(FiltroAutenticacion.USUARIO_ACTUAL, actual);

        HandlerMethod metodo = new HandlerMethod(
                new ControladorPrueba(),
                "rutaProtegida"
        );

        boolean resultado = interceptor.preHandle(
                peticion, new MockHttpServletResponse(), metodo
        );

        assertTrue(resultado);
        verify(servicio).comprobarRangos(actual, new Rango[]{Rango.AGENTE});
    }
}