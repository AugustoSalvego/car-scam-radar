package com.radarclassicos.config;

import com.radarclassicos.risco.AnalisadorDeRisco;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra o AnalisadorDeRisco como um bean do Spring.
 * A classe em si continua Java puro, sem anotações do Spring.
 */
@Configuration
public class RiscoConfig {

    @Bean
    public AnalisadorDeRisco analisadorDeRisco() {
        return new AnalisadorDeRisco();
    }
}
