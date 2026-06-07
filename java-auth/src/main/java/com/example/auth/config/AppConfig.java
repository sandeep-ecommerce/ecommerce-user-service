package com.example.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Central application configuration for the authentication microservice.
 *
 * <p>Declares shared infrastructure beans that are injected across service
 * and controller layers.
 */
@Configuration
public class AppConfig {

    /**
     * Provides a {@link BCryptPasswordEncoder} with a work factor of 10.
     *
     * <p>A work factor of 10 is the OWASP-recommended minimum; it makes each
     * hash computation take ~100 ms on modern hardware, which is sufficient to
     * deter brute-force attacks while remaining acceptable for login latency.
     *
     * @return configured {@link BCryptPasswordEncoder} instance
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
