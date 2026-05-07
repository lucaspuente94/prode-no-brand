package com.prode.tetrapak.scheduler;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;
import com.prode.tetrapak.service.MundialApiService;
import com.prode.tetrapak.service.PodioService;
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
    private final PodioService podioService;

    public EvaluadorPronosticos(MundialApiService mundialApiService,
                                PronosticoService pronosticoService,
                                PodioService podioService) {
        this.mundialApiService = mundialApiService;
        this.pronosticoService = pronosticoService;
        this.podioService = podioService;
    }

    @Scheduled(fixedDelay = 300_000) // cada 5 minutos
    public void evaluarPartidosFinalizados() {
        List<PartidoMundialDto> finalizados = mundialApiService.obtenerPartidosFinalizados();

        if (finalizados.isEmpty()) return;

        int totalEvaluados = 0;
        for (PartidoMundialDto partido : finalizados) {
            // Solo evaluar si tiene resultado real
            if (partido.getGolesLocal() == null || partido.getGolesVisitante() == null) continue;

            // Para partidos eliminatorios que van a tiempo extra, usar el marcador al final
            // de los 90 minutos reglamentarios (tiempoCompleto), no el total final (golesLocal
            // incluye goles en tiempo extra). Fallback a golesLocal para fase de grupos donde
            // tiempoCompleto puede no estar disponible.
            int golesLocalEval;
            int golesVisitanteEval;
            if (partido.getTiempoCompleto() != null
                    && partido.getTiempoCompleto().getLocal() != null
                    && partido.getTiempoCompleto().getVisitante() != null) {
                golesLocalEval    = partido.getTiempoCompleto().getLocal();
                golesVisitanteEval = partido.getTiempoCompleto().getVisitante();
            } else {
                golesLocalEval    = partido.getGolesLocal();
                golesVisitanteEval = partido.getGolesVisitante();
            }

            // Ganador de penales — solo aplica cuando el partido llegó a penales
            String ganadorPenalesReal = null;
            if (partido.getPenales() != null
                    && partido.getPenales().getLocal() != null
                    && partido.getPenales().getVisitante() != null) {
                ganadorPenalesReal = partido.getPenales().getLocal() > partido.getPenales().getVisitante()
                        ? "LOCAL" : "VISITANTE";
            }

            int evaluados = pronosticoService.evaluarPartido(
                    partido.getId(),
                    golesLocalEval,
                    golesVisitanteEval,
                    ganadorPenalesReal
            );
            totalEvaluados += evaluados;
        }

        if (totalEvaluados > 0) {
            log.info("Evaluados {} pronósticos de {} partidos finalizados.", totalEvaluados, finalizados.size());
        }

        // Intentar evaluar podios si el torneo terminó (Final + 3er puesto finalizados)
        evaluarPodioSiCorresponde();
    }

    private void evaluarPodioSiCorresponde() {
        // Fuente principal: API de eliminatorias (final + 3er puesto)
        Long[] podioReal = mundialApiService.obtenerResultadoPodioDesdeEliminatorias();
        if (podioReal == null) {
            // Fallback legacy
            podioReal = mundialApiService.obtenerResultadoPodio();
        }
        if (podioReal == null) return; // torneo aún no terminó

        int evaluados = podioService.evaluarPodios(podioReal[0], podioReal[1], podioReal[2]);
        if (evaluados > 0) {
            log.info("Podios evaluados — {} usuarios procesados (1º={}, 2º={}, 3º={})",
                    evaluados, podioReal[0], podioReal[1], podioReal[2]);
        }
    }
}
