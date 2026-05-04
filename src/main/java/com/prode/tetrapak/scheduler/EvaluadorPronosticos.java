package com.prode.tetrapak.scheduler;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;
import com.prode.tetrapak.service.MundialApiService;
import com.prode.tetrapak.service.PronosticoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Cada 5 minutos busca partidos finalizados y evalúa los pronósticos pendientes.
 * Un pronóstico se evalúa exactamente una vez (cuando el partido termina).
 */
@Component
public class EvaluadorPronosticos {

    private static final Logger log = LoggerFactory.getLogger(EvaluadorPronosticos.class);

    private final MundialApiService mundialApiService;
    private final PronosticoService pronosticoService;

    public EvaluadorPronosticos(MundialApiService mundialApiService,
                                PronosticoService pronosticoService) {
        this.mundialApiService = mundialApiService;
        this.pronosticoService = pronosticoService;
    }

    @Scheduled(fixedDelay = 300_000) // cada 5 minutos
    public void evaluarPartidosFinalizados() {
        List<PartidoMundialDto> finalizados = mundialApiService.obtenerPartidosFinalizados();

        if (finalizados.isEmpty()) return;

        int totalEvaluados = 0;
        for (PartidoMundialDto partido : finalizados) {
            // Solo evaluar si tiene resultado real
            if (partido.getGolesLocal() == null || partido.getGolesVisitante() == null) continue;

            // Determinar ganador de penales si aplica
            String ganadorPenalesReal = null;
            if (partido.getPenales() != null
                    && partido.getPenales().getLocal() != null
                    && partido.getPenales().getVisitante() != null) {
                ganadorPenalesReal = partido.getPenales().getLocal() > partido.getPenales().getVisitante()
                        ? "LOCAL" : "VISITANTE";
            }

            int evaluados = pronosticoService.evaluarPartido(
                    partido.getId(),
                    partido.getGolesLocal(),
                    partido.getGolesVisitante(),
                    ganadorPenalesReal
            );
            totalEvaluados += evaluados;
        }

        if (totalEvaluados > 0) {
            log.info("Evaluados {} pronósticos de {} partidos finalizados.", totalEvaluados, finalizados.size());
        }
    }
}
