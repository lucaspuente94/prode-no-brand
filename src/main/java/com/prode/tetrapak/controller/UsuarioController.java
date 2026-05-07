package com.prode.tetrapak.controller;

import com.prode.tetrapak.dto.auth.ActualizarPerfilRequest;
import com.prode.tetrapak.dto.auth.AuthResponse;
import com.prode.tetrapak.dto.stats.UserStatsResponse;
import com.prode.tetrapak.service.AuthService;
import com.prode.tetrapak.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final AuthService authService;
    private final RankingService rankingService;

    public UsuarioController(AuthService authService, RankingService rankingService) {
        this.authService = authService;
        this.rankingService = rankingService;
    }

    @PutMapping("/me")
    @Operation(summary = "Actualizar perfil del usuario autenticado")
    public ResponseEntity<AuthResponse> actualizarPerfil(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ActualizarPerfilRequest req) {
        return ResponseEntity.ok(authService.actualizarPerfil(userDetails.getUsername(), req));
    }

    @GetMapping("/me/stats")
    @Operation(summary = "Estadísticas del usuario autenticado (puntos, exactos, acertados, errados)")
    public ResponseEntity<UserStatsResponse> misStats(
            @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(rankingService.calcularStatsUsuario(userDetails.getUsername()));
    }
}
