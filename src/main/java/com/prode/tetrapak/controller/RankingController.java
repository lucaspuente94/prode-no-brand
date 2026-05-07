package com.prode.tetrapak.controller;

import com.prode.tetrapak.dto.ranking.RankingItemDto;
import com.prode.tetrapak.service.EvaluacionEnVivoService;
import com.prode.tetrapak.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ranking")
@Tag(name = "Ranking")
public class RankingController {

    private final RankingService rankingService;
    private final EvaluacionEnVivoService evaluacionEnVivoService;

    public RankingController(RankingService rankingService,
                             EvaluacionEnVivoService evaluacionEnVivoService) {
        this.rankingService = rankingService;
        this.evaluacionEnVivoService = evaluacionEnVivoService;
    }

    @GetMapping
    @Operation(summary = "Ranking global ordenado por puntos")
    public ResponseEntity<List<RankingItemDto>> obtenerRanking() {
        evaluacionEnVivoService.sincronizarSiCorresponde();
        return ResponseEntity.ok(rankingService.calcularRanking());
    }

    @GetMapping("/sector/{sector}")
    @Operation(summary = "Ranking filtrado por sector/área")
    public ResponseEntity<List<RankingItemDto>> obtenerRankingPorSector(@PathVariable String sector) {
        evaluacionEnVivoService.sincronizarSiCorresponde();
        return ResponseEntity.ok(rankingService.calcularRankingPorSector(sector));
    }
}
