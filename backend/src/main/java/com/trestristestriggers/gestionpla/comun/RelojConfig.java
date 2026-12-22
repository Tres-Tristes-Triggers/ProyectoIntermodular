package com.trestristestriggers.gestionpla.comun;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * El reloj de la aplicación, en hora de Madrid. Pídelo en el constructor y usa {@code LocalDate.now(reloj)}
 * para «hoy» e {@code Instant.now(reloj)} para «ahora»: así las pruebas pueden fijar la hora.
 */
@Configuration
public class RelojConfig {

    @Bean
    Clock reloj() {
        return Clock.system(ZoneId.of("Europe/Madrid"));
    }
}
