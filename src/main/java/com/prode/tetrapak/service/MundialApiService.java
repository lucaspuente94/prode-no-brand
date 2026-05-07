package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;
import com.prode.tetrapak.dto.mundial.ResumenMundialDto;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Consume la API central del Mundial en localhost:8080/api/mundial.
 * Si la API no está disponible, retorna listas vacías para no romper el flujo.
 */
@Service
public class MundialApiService {

    private static final Logger log = LoggerFactory.getLogger(MundialApiService.class);

    private final RestClient restClient;
    private final String mundialApiUrl;
    private final String temporada;
    private final String eliminatoriasUrl;
    private static final Map<String, Long> TEAM_ID_BY_NAME = Map.ofEntries(
            Map.entry("estados unidos", 1L), Map.entry("mexico", 2L), Map.entry("canada", 3L), Map.entry("jamaica", 4L),
            Map.entry("argentina", 5L), Map.entry("uruguay", 6L), Map.entry("chile", 7L), Map.entry("ecuador", 8L),
            Map.entry("brasil", 9L), Map.entry("colombia", 10L), Map.entry("paraguay", 11L), Map.entry("bolivia", 12L),
            Map.entry("francia", 13L), Map.entry("paises bajos", 14L), Map.entry("austria", 15L), Map.entry("inglaterra", 16L),
            Map.entry("espana", 17L), Map.entry("suiza", 18L), Map.entry("serbia", 19L), Map.entry("alemania", 20L),
            Map.entry("belgica", 21L), Map.entry("polonia", 22L), Map.entry("escocia", 23L), Map.entry("portugal", 24L),
            Map.entry("croacia", 25L), Map.entry("grecia", 26L), Map.entry("marruecos", 27L), Map.entry("tunez", 28L),
            Map.entry("japon", 29L), Map.entry("corea del sur", 30L), Map.entry("australia", 31L), Map.entry("arabia saudita", 32L),
            Map.entry("iran", 33L), Map.entry("nigeria", 34L), Map.entry("ghana", 35L), Map.entry("senegal", 36L),
            Map.entry("costa rica", 37L), Map.entry("panama", 38L), Map.entry("peru", 39L), Map.entry("camerun", 40L),
            Map.entry("gales", 41L), Map.entry("qatar", 42L), Map.entry("egipto", 43L), Map.entry("venezuela", 44L),
            Map.entry("honduras", 45L), Map.entry("nueva zelanda", 46L), Map.entry("ucrania", 47L), Map.entry("rep. checa", 48L),
            Map.entry("republica checa", 48L)
    );

    public MundialApiService(RestClient restClient,
                             @Value("${mundial-api.url}") String mundialApiUrl,
                             @Value("${mundial-api.temporada}") String temporada,
                             @Value("${mundial-api.eliminatorias-url:https://api-fixture.com.ar/api/mundial/eliminatorias?season=2026&league=1}") String eliminatoriasUrl) {
        this.restClient = restClient;
        this.mundialApiUrl = mundialApiUrl;
        this.temporada = temporada;
        this.eliminatoriasUrl = eliminatoriasUrl;
    }

    public ResumenMundialDto obtenerResumen() {
        try {
            return restClient.get()
                    .uri(mundialApiUrl + "/api/mundial")
                    .header("X-Season", temporada)
                    .retrieve()
                    .body(ResumenMundialDto.class);
        } catch (RestClientException e) {
            log.error("No se pudo conectar con la API del mundial ({}): {}", mundialApiUrl, e.getMessage());
            return null;
        }
    }

    public List<PartidoMundialDto> obtenerTodosLosPartidos() {
        ResumenMundialDto resumen = obtenerResumen();
        if (resumen == null || resumen.getPartidos() == null) return Collections.emptyList();
        List<PartidoMundialDto> todos = resumen.getPartidos().getTodos();
        return todos != null ? todos : Collections.emptyList();
    }

    public List<PartidoMundialDto> obtenerPartidosFinalizados() {
        ResumenMundialDto resumen = obtenerResumen();
        if (resumen == null || resumen.getPartidos() == null) return Collections.emptyList();
        List<PartidoMundialDto> finalizados = resumen.getPartidos().getFinalizados();
        return finalizados != null ? finalizados : Collections.emptyList();
    }

    /**
     * Intenta determinar el resultado real del podio del torneo.
     * Requiere que la Final y el partido por el 3er puesto estén finalizados.
     *
     * @return array [primero, segundo, tercero] con los IDs de equipo, o null si el torneo no terminó
     */
    public Long[] obtenerResultadoPodio() {
        List<PartidoMundialDto> finalizados = obtenerPartidosFinalizados();

        Long primero = null, segundo = null, tercero = null;

        for (PartidoMundialDto p : finalizados) {
            String ronda = p.getRonda();
            if (ronda == null) continue;

            if ("Final".equals(ronda)) {
                Long ganador = determinarGanador(p);
                Long perdedor = determinarPerdedor(p, ganador);
                primero = ganador;
                segundo = perdedor;
            } else if (ronda.contains("Tercer") || ronda.contains("tercer")) {
                tercero = determinarGanador(p);
            }
        }

        if (primero == null || segundo == null || tercero == null) return null;
        return new Long[]{primero, segundo, tercero};
    }

    /**
     * Resultado de podio desde API de eliminatorias.
     * 1º y 2º se determinan por ganador/perdedor de la final.
     * 3º se determina por ganador del partido por el tercer puesto (si existe y está finalizado).
     */
    public Long[] obtenerResultadoPodioDesdeEliminatorias() {
        try {
            JsonNode root = restClient.get()
                    .uri(eliminatoriasUrl)
                    .retrieve()
                    .body(JsonNode.class);

            if (root == null || !root.has("fases")) return null;
            JsonNode fases = root.get("fases");

            JsonNode finalMatch = findFirstFinishedMatchByPhaseCode(fases, "FINAL");
            if (finalMatch == null) return null;

            String finalLocal = asText(finalMatch.at("/local/nombre"));
            String finalVisitante = asText(finalMatch.at("/visitante/nombre"));
            Integer gl = asIntNullable(finalMatch.get("golesLocal"));
            Integer gv = asIntNullable(finalMatch.get("golesVisitante"));
            if (gl == null || gv == null) return null;

            String winnerName;
            String loserName;
            if (gl > gv) {
                winnerName = finalLocal;
                loserName = finalVisitante;
            } else if (gv > gl) {
                winnerName = finalVisitante;
                loserName = finalLocal;
            } else {
                Integer pl = asIntNullable(finalMatch.at("/penales/local"));
                Integer pv = asIntNullable(finalMatch.at("/penales/visitante"));
                if (pl == null || pv == null) return null;
                winnerName = pl > pv ? finalLocal : finalVisitante;
                loserName = pl > pv ? finalVisitante : finalLocal;
            }

            Long primero = resolveMockTeamIdByName(winnerName);
            Long segundo = resolveMockTeamIdByName(loserName);
            if (primero == null || segundo == null) return null;

            Long tercero = null;
            JsonNode thirdMatch = findFirstFinishedMatchByPhaseCode(fases, "TERCER_PUESTO");
            if (thirdMatch != null) {
                String thirdLocal = asText(thirdMatch.at("/local/nombre"));
                String thirdVisitante = asText(thirdMatch.at("/visitante/nombre"));
                Integer tgl = asIntNullable(thirdMatch.get("golesLocal"));
                Integer tgv = asIntNullable(thirdMatch.get("golesVisitante"));
                if (tgl != null && tgv != null) {
                    String thirdWinner;
                    if (tgl > tgv) thirdWinner = thirdLocal;
                    else if (tgv > tgl) thirdWinner = thirdVisitante;
                    else {
                        Integer tpl = asIntNullable(thirdMatch.at("/penales/local"));
                        Integer tpv = asIntNullable(thirdMatch.at("/penales/visitante"));
                        thirdWinner = (tpl != null && tpv != null && tpl > tpv) ? thirdLocal : thirdVisitante;
                    }
                    tercero = resolveMockTeamIdByName(thirdWinner);
                }
            }

            return new Long[]{primero, segundo, tercero};
        } catch (Exception e) {
            log.warn("No se pudo obtener podio desde eliminatorias ({}): {}", eliminatoriasUrl, e.getMessage());
            return null;
        }
    }

    private JsonNode findFirstFinishedMatchByPhaseCode(JsonNode fases, String code) {
        if (fases == null || !fases.isArray()) return null;
        for (JsonNode fase : fases) {
            if (!code.equals(asText(fase.get("codigo")))) continue;
            JsonNode partidos = fase.get("partidos");
            if (partidos == null || !partidos.isArray()) return null;
            for (JsonNode p : partidos) {
                if (isFinishedMatch(p)) return p;
            }
        }
        return null;
    }

    private boolean isFinishedMatch(JsonNode p) {
        String corto = asText(p.get("estadoCorto"));
        String largo = asText(p.get("estadoLargo")).toLowerCase();
        return "FT".equals(corto) || "AET".equals(corto) || "PEN".equals(corto) || largo.contains("final");
    }

    private String asText(JsonNode n) {
        return n == null || n.isMissingNode() || n.isNull() ? "" : n.asText("");
    }

    private Integer asIntNullable(JsonNode n) {
        if (n == null || n.isMissingNode() || n.isNull()) return null;
        return n.isInt() || n.isLong() ? n.asInt() : null;
    }

    private Long resolveMockTeamIdByName(String name) {
        if (name == null || name.isBlank()) return null;
        String normalized = normalizeName(name);
        return TEAM_ID_BY_NAME.get(normalized);
    }

    private String normalizeName(String name) {
        return name
                .toLowerCase()
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u")
                .replace("ü", "u")
                .trim();
    }

    /** Determina el equipo ganador de un partido usando el marcador reglamentario + TE + penales. */
    private Long determinarGanador(PartidoMundialDto p) {
        if (p.getEquipoLocal() == null || p.getEquipoVisitante() == null) return null;

        int local, visitante;
        if (p.getTiempoCompleto() != null && p.getTiempoCompleto().getLocal() != null) {
            local     = p.getTiempoCompleto().getLocal();
            visitante = p.getTiempoCompleto().getVisitante();
        } else if (p.getGolesLocal() != null) {
            local     = p.getGolesLocal();
            visitante = p.getGolesVisitante();
        } else {
            return null;
        }

        if (local > visitante) return p.getEquipoLocal().getId();
        if (visitante > local) return p.getEquipoVisitante().getId();

        // Empate en 90' → chequear tiempo extra
        if (p.getTiempoExtra() != null && p.getTiempoExtra().getLocal() != null) {
            int etL = p.getTiempoExtra().getLocal();
            int etV = p.getTiempoExtra().getVisitante();
            if (etL > etV) return p.getEquipoLocal().getId();
            if (etV > etL) return p.getEquipoVisitante().getId();
        }

        // Empate en TE → penales
        if (p.getPenales() != null && p.getPenales().getLocal() != null) {
            return p.getPenales().getLocal() > p.getPenales().getVisitante()
                    ? p.getEquipoLocal().getId()
                    : p.getEquipoVisitante().getId();
        }

        return null;
    }

    private Long determinarPerdedor(PartidoMundialDto p, Long ganadorId) {
        if (ganadorId == null || p.getEquipoLocal() == null || p.getEquipoVisitante() == null) return null;
        Long localId     = p.getEquipoLocal().getId();
        Long visitanteId = p.getEquipoVisitante().getId();
        if (ganadorId.equals(localId))     return visitanteId;
        if (ganadorId.equals(visitanteId)) return localId;
        return null;
    }
}
