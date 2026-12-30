package com.ferry.sunservice.controller;

import com.ferry.sunservice.model.User;
import com.ferry.sunservice.repository.UserRepository;
import com.ferry.sunservice.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class AuthController {

    @Autowired private UserRepository userRepository; // Neu: Repository statt Hash-String
    @Autowired private JwtService jwtService;
    @Autowired private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String rawPassword = credentials.get("password");

        return userRepository.findByUsername(username)
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPassword()))
                .map(user -> {
                    String token = jwtService.generateToken(user.getUsername());
                    return ResponseEntity.ok(Map.of("token", token));
                })
                .orElse(ResponseEntity.status(401).build());
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody PasswordChangeRequest request,
            Authentication authentication) {
        if (request == null || request.currentPassword() == null || request.newPassword() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Beide Passwortfelder sind erforderlich."));
        }

        String newPassword = request.newPassword();
        int passwordBytes = newPassword.getBytes(StandardCharsets.UTF_8).length;
        if (newPassword.length() < 12 || passwordBytes > 72) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Das neue Passwort muss mindestens 12 Zeichen und höchstens 72 UTF-8-Bytes haben."));
        }

        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        if (user == null || !passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Das aktuelle Passwort ist falsch."));
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Das neue Passwort muss sich vom aktuellen unterscheiden."));
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

    public record PasswordChangeRequest(String currentPassword, String newPassword) {}
}