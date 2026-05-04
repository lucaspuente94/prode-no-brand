package com.prode.tetrapak.controller;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;
import com.prode.tetrapak.dto.mundial.ResumenMundialDto;
import com.prode.tetrapak.dto.partido.MatchDto;
import com.prode.tetrapak.dto.partido.PartidoFrontDto;
import com.prode.tetrapak.service.GrupoService;
import com.prode.tetrapak.service.MundialApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/partidos")
@Tag(name = "Partidos", description = "Partidos del Mundial procesados para el front")
@CrossOrigin(origins = "*")
public class PartidoController {

    private final MundialApiService mundialApiService;
    private final GrupoService grupoService;

    public PartidoController(MundialApiService mundialApiService, GrupoService grupoService) {
        this.mundialApiService = mundialApiService;
        this.grupoService = grupoService;
    }

    @GetMapping
    @Operation(summary = "Todos los partidos con forma lista para el front")
    public ResponseEntity<List<PartidoFrontDto>> obtenerTodos() {
        List<PartidoFrontDto> partidos = mundialApiService.obtenerTodosLosPartidos()
                .stream()
                .map(PartidoFrontDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(partidos);
    }

    @GetMapping("/grupos")
    @Operation(summary = "Partidos de fase de grupos agrupados por ronda")
    public ResponseEntity<?> obtenerGrupos() {
        List<PartidoFrontDto> grupos = mundialApiService.obtenerTodosLosPartidos()
                .stream()
                .map(PartidoFrontDto::from)
                .filter(p -> "GRUPOS".equals(p.getFase()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(grupos);
    }

    @GetMapping("/eliminacion")
    @Operation(summary = "Partidos de fase eliminatoria")
    public ResponseEntity<List<PartidoFrontDto>> obtenerEliminacion() {
        List<PartidoFrontDto> elim = mundialApiService.obtenerTodosLosPartidos()
                .stream()
                .map(PartidoFrontDto::from)
                .filter(p -> "ELIMINACION".equals(p.getFase()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(elim);
    }

    @GetMapping("/en-curso")
    @Operation(summary = "Partidos que están jugándose ahora")
    public ResponseEntity<List<PartidoFrontDto>> obtenerEnCurso() {
        List<PartidoFrontDto> vivos = mundialApiService.obtenerTodosLosPartidos()
                .stream()
                .map(PartidoFrontDto::from)
                .filter(p -> "EN_CURSO".equals(p.getEstado()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(vivos);
    }

    @GetMapping("/mundial")
    @Operation(summary = "Proxy directo al API central del mundial (respuesta cruda procesada)")
    public ResponseEntity<ResumenMundialDto> obtenerMundial() {
        ResumenMundialDto resumen = mundialApiService.obtenerResumen();
        if (resumen == null) return ResponseEntity.status(503).build();
        return ResponseEntity.ok(resumen);
    }

    
    @GetMapping("/v1/matches")
    @Operation(summary = "Todos los partidos en formato compatible con el frontend Vue")
    public ResponseEntity<List<MatchDto>> obtenerMatchesV1() {
        List<PartidoMundialDto> partidos = mundialApiService.obtenerTodosLosPartidos();
        Map<Long, String> gruposPorEquipo = grupoService.calcularGrupos(partidos);

        List<MatchDto> matches = partidos.stream()
                .map(p -> {
                    String groupLetter = null;
                    if (p.getEquipoLocal() != null) {
                        groupLetter = gruposPorEquipo.get(p.getEquipoLocal().getId());
                    }
                    return MatchDto.from(p, groupLetter);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(matches);
    }
}
