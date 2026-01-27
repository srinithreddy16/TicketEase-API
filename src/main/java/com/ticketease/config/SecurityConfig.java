package com.ticketease.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF for API testing (enable in production)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/health", "/api/hello", "/api/tickets/**").permitAll() // Allow public access for testing
                .anyRequest().authenticated() // All other endpoints require authentication
            );
        
        return http.build();
    }
}
