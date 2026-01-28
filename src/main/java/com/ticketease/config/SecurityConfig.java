package com.ticketease.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // REST API with Basic auth; CSRF not needed
            .httpBasic(Customizer.withDefaults()) // Validate username/password via UserDetailsService
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll() // Auth endpoints public
                .requestMatchers("/api/health", "/api/hello").permitAll() // Health checks public
                .requestMatchers(HttpMethod.PUT, "/api/tickets/*/assign").hasRole("ADMIN") // Only ADMIN assigns
                .requestMatchers("/api/tickets", "/api/tickets/**").authenticated() // Create/view etc. require login
                .anyRequest().authenticated()
            );

        return http.build();
    }
}
