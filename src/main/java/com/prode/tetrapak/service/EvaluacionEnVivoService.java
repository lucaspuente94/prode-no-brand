package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Dispara evaluación de pronósticos/podio bajo demanda para minimizar desfase en UI.
 * Tiene cooldown para evitar sobrecargar la API externa ante múltiples requests concurrentes.
 */
@Service
public class EvaluacionEnVivoService {

    private static final Logger log = LoggerFactory.getLogger(EvaluacionEnVivoService.class);
    private static final long COOLDOWN_MS = 15_000L;

    private final MundialApiService mundialApiService;
    private final PronosticoService pronosticoService;
    private final PodioService podioService;

    private volatile long lastRunMs = 0L;

    public EvaluacionEnVivoService(MundialApiService mundialApiService,
                                   PronosticoService pronosticoService,
                                   PodioService podioService) {
        this.mundialApiService = mundialApiService;
        this.pronosticoService = pronosticoService;
        this.podioService = podioService;
    }

    public void sincronizarSiCorresponde() {
        long now = System.currentTimeMillis();
        if ((now - lastRunMs) < COOLDOWN_MS) return;
        synchronized (this) {
            now = System.currentTimeMillis();
            if ((now - lastRunMs) < COOLDOWN_MS) return;
            ejecutarSync(now);
        }
    }

    private void ejecutarSync(long nowMs) {
        try {
            List<PartidoMundialDto> finalizados = mundialApiService.obtenerPartidosFinalizados();
            int totalEvaluados = 0;
            for (PartidoMundialDto partido : finalizados) {
                if (partido.getGolesLocal() == null || partido.getGolesVisitante() == null) continue;

                int golesLocalEval;
                int golesVisitanteEval;
                if (partido.getTiempoCompleto() != null
                        && partido.getTiempoCompleto().getLocal() != null
                        && partido.getTiempoCompleto().getVisitante() != null) {
                    golesLocalEval = partido.getTiempoCompleto().getLocal();
                    golesVisitanteEval = partido.getTiempoCompleto().getVisitante();
                } else {
                    golesLocalEval = partido.getGolesLocal();
                    golesVisitanteEval = partido.getGolesVisitante();
                }

                String ganadorPenalesReal = null;
                if (partido.getPenales() != null
                        && partido.getPenales().getLocal() != null
                        && partido.getPenales().getVisitante() != null) {
                    ganadorPenalesReal = partido.getPenales().getLocal() > partido.getPenales().getVisitante()
                            ? "LOCAL" : "VISITANTE";
                }

                totalEvaluados += pronosticoService.evaluarPartido(
                        partido.getId(),
                        golesLocalEval,
                        golesVisitanteEval,
                        ganadorPenalesReal
                );
            }

            Long[] podio = mundialApiService.obtenerResultadoPodioDesdeEliminatorias();
            if (podio == null) podio = mundialApiService.obtenerResultadoPodio();
            if (podio != null) {
                podioService.evaluarPodios(podio[0], podio[1], podio[2]);
            }

            if (totalEvaluados > 0) {
                log.info("Sync en vivo aplicado — {} pronósticos evaluados", totalEvaluados);
            }
        } catch (Exception e) {
            log.warn("Sync en vivo omitido por error: {}", e.getMessage());
        } finally {
            lastRunMs = nowMs;
        }
    }
}
