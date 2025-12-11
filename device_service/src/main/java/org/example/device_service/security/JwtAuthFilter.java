package org.example.device_service.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        if (!jwtService.validateToken(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String role = jwtService.extractRole(token);
            String username = jwtService.extractUsername(token);

            // 💡 ADAUGĂ ACEASTĂ LINIE
            System.out.println("DEBUG JWT: Extracted Role: " + role);

            // 🔑 CORECȚIE FINALĂ: Asigură că folosim majuscule și prefixul cerut
            List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + role.toUpperCase())
            );

            // 🔑 SETAREA CONTEXTULUI: Folosim Username-ul ca principal
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            username, // Principal
                            null,
                            authorities
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            // Dacă tokenul nu poate fi parsatt (expirat, corupt, etc.), nu setăm contextul
            System.err.println("Eroare la parsarea tokenului JWT: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}