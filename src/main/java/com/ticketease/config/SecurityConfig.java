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
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity  //saying spring "dont go to default filters in filterchain"
@EnableMethodSecurity // It allows you to protect individual methods using annotations like: @PreAuthorize@PostAuthorize
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:*",
                "http://127.0.0.1:*"
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(List.of("Authorization"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {  // HttpSecurity is an object provided by Spring Security
        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable()) // REST API with Basic auth; CSRF not needed for stateless REST APIs. work without CSRF tokens.
            .httpBasic(Customizer.withDefaults()) // Validate username/password via UserDetailsService (Pop up of the login) or for postman, default one. // auth -> auth is a lambda
            .authorizeHttpRequests(auth -> auth  //defines who can access which URL
                .requestMatchers("/api/auth/**").permitAll() // Auth endpoints public (api/auth/register) any one can access
                .requestMatchers("/api/health", "/api/hello").permitAll() // Health checks public
                .requestMatchers(HttpMethod.PUT, "/api/tickets/*/assign").hasRole("ADMIN") // Only ADMIN assigns. Only ADMIN can update tickets with his login credentials
                .requestMatchers("/api/tickets", "/api/tickets/**").authenticated() // Create/view etc. require login
                .anyRequest().authenticated()  // If a request didn’t match any rule above → require login
            );

        return http.build();  //Converts configuration into a SecurityFilterChain .Spring Security uses it at runtime
    }
}

//A @Configuration class with a @Bean method that takes HttpSecurity, configures it with .csrf(), .httpBasic(), .authorizeHttpRequests(), and returns http.build().
// Any req before it hits the controller it gets authorized with the above configurations
/*
AuthenticationManager (default one used with httpBasic()) is asked to
authenticate this “username + password” token.
The manager uses DaoAuthenticationProvider, which needs a UserDetailsService.
Spring injects your CustomUserDetailsService (the only UserDetailsService bean)
*/