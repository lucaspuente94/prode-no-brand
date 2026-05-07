package com.prode.tetrapak.controller;

import com.prode.tetrapak.dto.auth.AuthResponse;
import com.prode.tetrapak.dto.auth.LoginRequest;
import com.prode.tetrapak.dto.auth.RegistroRequest;
import com.prode.tetrapak.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private static final String COOKIE_NAME = "prode_sid";

    private final AuthService authService;
    private final int cookieMaxAgeSeconds;
    private final boolean cookieSecure;

    public AuthController(AuthService authService,
                          @Value("${jwt.expiracion-horas:24}") int expiracionHoras,
                          @Value("${cookie.secure:false}") boolean cookieSecure) {
        this.authService = authService;
        this.cookieMaxAgeSeconds = expiracionHoras * 3600;
        this.cookieSecure = cookieSecure;
    }

    @PostMapping("/registro")
    @Operation(summary = "Registrar nuevo usuario")
    public ResponseEntity<AuthResponse> registro(@Valid @RequestBody RegistroRequest req,
                                                 HttpServletResponse response) {
        AuthResponse auth = authService.registrar(req);
        setTokenCookie(response, auth.getToken());
        return ResponseEntity.ok(auth);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req,
                                              HttpServletResponse response) {
        AuthResponse auth = authService.login(req);
        setTokenCookie(response, auth.getToken());
        return ResponseEntity.ok(auth);
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener usuario actual a partir del token JWT")
    public ResponseEntity<AuthResponse> me(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(authService.meResponse(userDetails.getUsername()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        clearTokenCookie(response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/recuperar")
    @Operation(summary = "Solicitar recuperación de contraseña")
    public ResponseEntity<Map<String, String>> recuperar(@RequestBody Map<String, String> body) {
        String email = body.getOrDefault("email", "").trim().toLowerCase();
        if (!email.isBlank()) {
            log.info("Solicitud de recuperación de contraseña — email='{}'", email);
            // TODO: integrar servicio de email (SendGrid, SES, SMTP) cuando esté disponible
        }
        // Siempre responde OK para no revelar si el email existe
        return ResponseEntity.ok(Map.of("message", "Si el email existe, recibirás instrucciones en breve."));
    }

    private void setTokenCookie(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(Duration.ofSeconds(cookieMaxAgeSeconds))
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearTokenCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(Duration.ZERO)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
