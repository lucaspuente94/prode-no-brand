package com.prode.tetrapak.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiracion-horas}") int horasExpiracion) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = (long) horasExpiracion * 3600 * 1000;
        log.info("JwtUtil configurado — expiración: {} horas", horasExpiracion);
    }

    public String generarToken(Long userId, String email, String role) {
        Date expira = new Date(System.currentTimeMillis() + expirationMs);
        log.debug("Generando token JWT — userId={}, email='{}', role='{}', expira={}", userId, email, role, expira);
        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(expira)
                .signWith(secretKey)
                .compact();
    }

    public String extraerEmail(String token) {
        return parsear(token).getPayload().getSubject();
    }

    public Long extraerUserId(String token) {
        return parsear(token).getPayload().get("userId", Long.class);
    }

    public boolean esValido(String token) {
        try {
            parsear(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.debug("Token JWT expirado");
            return false;
        } catch (JwtException e) {
            log.debug("Token JWT malformado o firma inválida: {}", e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            log.debug("Token JWT vacío o nulo");
            return false;
        }
    }

    private Jws<Claims> parsear(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token);
    }
}
