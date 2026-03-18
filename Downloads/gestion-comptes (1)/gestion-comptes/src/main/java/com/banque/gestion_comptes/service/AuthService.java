package com.banque.gestion_comptes.service;

import com.banque.gestion_comptes.dto.AuthResponse;
import com.banque.gestion_comptes.dto.LoginRequest;
import com.banque.gestion_comptes.dto.RegisterRequest;
import com.banque.gestion_comptes.model.User;
import com.banque.gestion_comptes.repository.UserRepository;
import com.banque.gestion_comptes.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ➊ INSCRIPTION
    public AuthResponse register(RegisterRequest request) {

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé !");
        }

        // Créer le nouvel utilisateur
        User user = new User();
        user.setNom(request.getNom());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // ↑ passwordEncoder.encode() → Hashe le mot de passe
        //   "123456" devient "$2a$10$xKz7K5Q8r..."
        user.setRole(request.getRole());

        // Sauvegarder en BDD
        userRepository.save(user);

        // Générer un token JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        // Retourner le token
        return new AuthResponse(token);
    }

    // ➋ CONNEXION
    public AuthResponse login(LoginRequest request) {

        // Chercher l'utilisateur par email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email ou mot de passe incorrect !"));

        // Vérifier le mot de passe
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            // ↑ passwordEncoder.matches() compare :
            //   "123456" avec "$2a$10$xKz7K5Q8r..."
            throw new RuntimeException("Email ou mot de passe incorrect !");
        }

        // Générer un token JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        // Retourner le token
        return new AuthResponse(token);
    }
}