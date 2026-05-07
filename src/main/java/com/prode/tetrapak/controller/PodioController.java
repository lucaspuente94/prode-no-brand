package com.prode.tetrapak.controller;

import com.prode.tetrapak.dto.podio.PodioResponse;
import com.prode.tetrapak.entity.Podio;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.service.AuthService;
import com.prode.tetrapak.service.PodioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/podio")
@Tag(name = "Podio", description = "Pronóstico especial: 1er, 2do y 3er puesto del torneo")
@SecurityRequirement(name = "bearerAuth")
public class PodioController {

    private final PodioService podioService;
    private final AuthService authService;

    public PodioController(PodioService podioService, AuthService authService) {
        this.podioService = podioService;
        this.authService = authService;
    }

    @GetMapping
    @Operation(summary = "Obtener mi podio actual")
    public ResponseEntity<PodioResponse> obtenerMiPodio(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = authService.obtenerUsuarioActual(userDetails.getUsername());
        return podioService.obtenerPorUsuario(usuario.getId())
                .map(p -> ResponseEntity.ok(toDto(p)))
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping
    @Operation(summary = "Guardar o actualizar mi podio (firstId, secondId, thirdId)")
    public ResponseEntity<PodioResponse> guardarPodio(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Long> body) {
        Usuario usuario = authService.obtenerUsuarioActual(userDetails.getUsername());
        Podio podio = podioService.guardarOActualizar(
                usuario,
                body.get("firstId"),
                body.get("secondId"),
                body.get("thirdId")
        );
        return ResponseEntity.ok(toDto(podio));
    }

    private PodioResponse toDto(Podio p) {
        return new PodioResponse(p.getPrimerEquipoId(), p.getSegundoEquipoId(),
                p.getTercerEquipoId(), p.getPuntosOtorgados());
    }
}
