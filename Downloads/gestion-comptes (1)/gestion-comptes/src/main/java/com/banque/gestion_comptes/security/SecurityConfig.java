package com.banque.gestion_comptes.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Désactiver CSRF (pas besoin pour les API REST)
                .csrf(csrf -> csrf.disable())

                // Pas de sessions (on utilise JWT)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Règles d'accès aux routes
                .authorizeHttpRequests(auth -> auth

                        // ✅ Routes PUBLIQUES (tout le monde peut y accéder)
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()

                        // ✅ Routes ADMIN uniquement
                        .requestMatchers(HttpMethod.DELETE, "/api/comptes/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/comptes/**").hasRole("ADMIN")

                        // ✅ Routes USER et ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/comptes/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/comptes/**").hasAnyRole("USER", "ADMIN")

                        // ✅ Tout le reste nécessite une authentification
                        .anyRequest().authenticated()
                )

                // Ajouter le filtre JWT AVANT le filtre par défaut
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)

                // Autoriser les frames (pour H2 console)
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }

    // Bean pour hasher les mots de passe
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}