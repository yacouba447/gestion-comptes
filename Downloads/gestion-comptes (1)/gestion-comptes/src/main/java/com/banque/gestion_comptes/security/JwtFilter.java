package com.banque.gestion_comptes.security;

import com.banque.gestion_comptes.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // ➊ Récupérer le header "Authorization"
        String authHeader = request.getHeader("Authorization");

        // ➋ Vérifier si le header contient un token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Pas de token → on laisse passer (Spring Security décidera)
            filterChain.doFilter(request, response);
            return;
        }

        // ➌ Extraire le token (enlever "Bearer ")
        String token = authHeader.substring(7);

        try {
            // ➍ Extraire l'email du token
            String email = jwtUtil.extractEmail(token);

            // ➎ Vérifier que l'utilisateur n'est pas déjà authentifié
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // ➏ Vérifier si le token est valide
                if (jwtUtil.isTokenValid(token, email)) {

                    // ➐ Extraire le rôle
                    String role = jwtUtil.extractRole(token);

                    // ➑ Créer l'authentification
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    Collections.singletonList(authority)
                            );

                    // ➒ Enregistrer l'authentification dans le contexte Spring
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Token invalide → on ne fait rien (la requête sera rejetée)
        }

        // ➓ Continuer la chaîne de filtres
        filterChain.doFilter(request, response);
    }
}