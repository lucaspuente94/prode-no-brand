package com.prode.tetrapak.controller;

import com.prode.tetrapak.dto.pronostico.PronosticoRequest;
import com.prode.tetrapak.dto.pronostico.PronosticoResponse;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.service.AuthService;
import com.prode.tetrapak.service.EvaluacionEnVivoService;
import com.prode.tetrapak.service.PronosticoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pronosticos")
@Tag(name = "Pronósticos")
@SecurityRequirement(name = "bearerAuth")
public class PronosticoController {

    private final PronosticoService pronosticoService;
    private final AuthService authService;
    private final EvaluacionEnVivoService evaluacionEnVivoService;

    public PronosticoController(PronosticoService pronosticoService,
                                AuthService authService,
                                EvaluacionEnVivoService evaluacionEnVivoService) {
        this.pronosticoService = pronosticoService;
        this.authService = authService;
        this.evaluacionEnVivoService = evaluacionEnVivoService;
    }

    @PostMapping
    @Operation(summary = "Guardar o actualizar pronóstico (solo si el partido no terminó)")
    public ResponseEntity<PronosticoResponse> guardar(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PronosticoRequest req) {
        Usuario usuario = authService.obtenerUsuarioActual(userDetails.getUsername());
        return ResponseEntity.ok(pronosticoService.guardarOActualizar(usuario, req));
    }

    @GetMapping("/mis")
    @Operation(summary = "Mis pronósticos con puntos otorgados")
    public ResponseEntity<List<PronosticoResponse>> misPornosticos(
            @AuthenticationPrincipal UserDetails userDetails) {
        evaluacionEnVivoService.sincronizarSiCorresponde();
        Usuario usuario = authService.obtenerUsuarioActual(userDetails.getUsername());
        return ResponseEntity.ok(pronosticoService.obtenerMisPronosticos(usuario.getId()));
    }
}
