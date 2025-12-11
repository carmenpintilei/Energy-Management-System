package org.example.device_service.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.UUID;

@Component
public class JwtService {

    @Value("${JWT_SECRET}")
    private String secret;

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token.replace("Bearer ", ""))
                .getBody();
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // 🔑 NOU: Metoda pentru a extrage Username-ul din token
    public String extractUsername(String token) {
        Claims claims = extractAllClaims(token);
        return claims.getSubject() != null ? claims.getSubject() : claims.get("username", String.class);
    }

    public UUID extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        return UUID.fromString(claims.get("userId", String.class));
    }

    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        // Încercăm să obținem rolul ca String simplu (așa cum este emis)
        String role = claims.get("role", String.class);

        // Dacă rolul este null sau gol, aruncăm o excepție (deși Spring Security ar trebui să o gestioneze)
        if (role == null || role.isBlank()) {
            // Dacă rolul lipsește, îl tratăm ca o eroare de validare a tokenului
            throw new JwtException("Token-ul nu conține rolul (claim 'role' lipsește sau este gol).");
        }
        return role;
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token.replace("Bearer ", ""));
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}