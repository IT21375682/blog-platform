package com.blogger.blogger.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${cors.allowed-origins}") String originsProp) {
        CorsConfiguration cfg = new CorsConfiguration();

        // Split comma-separated origins from application.yml
        List<String> origins = Arrays.stream(originsProp.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();

        cfg.setAllowedOrigins(origins); // e.g. http://localhost:5173
        cfg.setAllowCredentials(true); // if you ever send cookies; fine to keep true
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("*")); // allow Authorization, Content-Type, etc.
        cfg.setExposedHeaders(List.of("Location")); // optional

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
}
