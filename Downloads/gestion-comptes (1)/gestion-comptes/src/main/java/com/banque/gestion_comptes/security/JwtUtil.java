package com.banque.gestion_comptes.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    // Clé secrète pour signer les tokens (minimum 32 caractères)
    private final String SECRET = "MaCleSecreteSuperLongueEtSecurisee123456789";

    // Durée de validité du token : 24 heures (en millisecondes)
    private final long EXPIRATION = 1000 * 60 * 60 * 24;

    // Génère la clé de signature
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    // ➊ CRÉER un token JWT
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .subject(email)                                    // Qui est l'utilisateur
                .claim("role", role)                               // Son rôle (USER/ADMIN)
                .issuedAt(new Date())                              // Date de création
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))  // Date d'expiration
                .signWith(getSigningKey())                         // Signe avec la clé secrète
                .compact();                                        // Construit le token
    }

    // ➋ EXTRAIRE toutes les informations du token
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())    // Vérifie la signature
                .build()
                .parseSignedClaims(token)       // Décode le token
                .getPayload();                  // Récupère les données
    }

    // ➌ EXTRAIRE l'email du token
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // ➍ EXTRAIRE le rôle du token
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    // ➎ VÉRIFIER si le token est expiré
    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    // ➏ VÉRIFIER si le token est valide
    public boolean isTokenValid(String token, String email) {
        String tokenEmail = extractEmail(token);
        return (tokenEmail.equals(email) && !isTokenExpired(token));
    }
}