package com.prode.tetrapak.controller;

import com.prode.tetrapak.entity.Podio;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.service.AuthService;
import com.prode.tetrapak.service.PodioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/podio")
@Tag(name = "Podio", description = "Pronóstico especial: 1er, 2do y 3er puesto del torneo")
@CrossOrigin(origins = "*")
public class PodioController {

    private final PodioService podioService;
    private final AuthService authService;

    public PodioController(PodioService podioService, AuthService authService) {
        this.podioService = podioService;
        this.authService = authService;
    }

    @GetMapping
    @Operation(summary = "Obtener mi podio actual")
    public ResponseEntity<?> obtenerMiPodio(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = authService.obtenerUsuarioActual(userDetails.getUsername());
        return podioService.obtenerPorUsuario(usuario.getId())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping
    @Operation(summary = "Guardar o actualizar mi podio (primerEquipoId, segundoEquipoId, tercerEquipoId)")
    public ResponseEntity<Podio> guardarPodio(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Long> body) {
        Usuario usuario = authService.obtenerUsuarioActual(userDetails.getUsername());
        Podio podio = podioService.guardarOActualizar(
                usuario,
                body.get("primerEquipoId"),
                body.get("segundoEquipoId"),
                body.get("tercerEquipoId")
        );
        return ResponseEntity.ok(podio);
    }
}
