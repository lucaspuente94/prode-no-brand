package com.prode.tetrapak.dto.partido;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;

/**
 * DTO en el formato exacto que consume el frontend Vue (prode-tetra-pak-ui).
 * Campos alineados con matchesStore.js y scoring.js del front.
 */
public class MatchDto {

    private Long id;

    /** ID interno del equipo (para podio) */
    private Long homeTeamId;
    private Long awayTeamId;

    /** FIFA 3-letter code: ARG, BRA, MEX... */
    private String homeTeamCode;
    private String awayTeamCode;

    /** Nombre en español */
    private String homeTeamName;
    private String awayTeamName;

    /** GROUP | R32 | R16 | QF | SF | THIRD | FINAL */
    private String phase;

    /** Solo para fase de grupos: "A", "B", ... "L" */
    private String groupLetter;

    /** ISO 8601 datetime */
    private String kickoffAt;

    /** SCHEDULED | LIVE | FINISHED */
    private String status;

    /** Resultado al final del partido (incluyendo tiempo extra si aplica). null si no inició. */
    private ResultDto result;

    /**
     * Resultado al final de los 90 minutos reglamentarios.
     * Igual a {@code result} en fase de grupos. Diferente en eliminatorias con tiempo extra.
     * Es el marcador que se compara contra el pronóstico del usuario.
     */
    private ResultDto resultRegulation;

    /** "LOCAL" | "VISITANTE" — solo presente si el partido se definió por penales. */
    private String penaltyWinner;

    private String stadiumName;
    private String city;

    // ── Factory ───────────────────────────────────────────────────────────

    public static MatchDto from(PartidoMundialDto p, String groupLetter) {
        MatchDto dto = new MatchDto();
        dto.id = p.getId();
        dto.kickoffAt = p.getFecha();
        dto.stadiumName = p.getEstadio();
        dto.city = p.getCiudad();

        if (p.getEquipoLocal() != null) {
            dto.homeTeamId = p.getEquipoLocal().getId();
            dto.homeTeamName = p.getEquipoLocal().getNombre();
            dto.homeTeamCode = CodigoEquipoMapper.obtenerCodigo(
                    p.getEquipoLocal().getNombre(), p.getEquipoLocal().getNombreOriginal());
        }
        if (p.getEquipoVisitante() != null) {
            dto.awayTeamId = p.getEquipoVisitante().getId();
            dto.awayTeamName = p.getEquipoVisitante().getNombre();
            dto.awayTeamCode = CodigoEquipoMapper.obtenerCodigo(
                    p.getEquipoVisitante().getNombre(), p.getEquipoVisitante().getNombreOriginal());
        }

        dto.phase = mapearFase(p.getRonda());
        dto.groupLetter = groupLetter;
        dto.status = mapearStatus(p.getEstadoCorto());

        // Resultado final (puede incluir goles en tiempo extra)
        if (p.getGolesLocal() != null || p.getGolesVisitante() != null) {
            dto.result = new ResultDto(p.getGolesLocal(), p.getGolesVisitante());
        }

        // Resultado a los 90 min reglamentarios — es el que se usa para evaluar pronósticos
        if (p.getTiempoCompleto() != null
                && p.getTiempoCompleto().getLocal() != null
                && p.getTiempoCompleto().getVisitante() != null) {
            dto.resultRegulation = new ResultDto(
                    p.getTiempoCompleto().getLocal(), p.getTiempoCompleto().getVisitante());
        } else {
            dto.resultRegulation = dto.result; // En grupos tiempoCompleto = resultado final
        }

        // Ganador de penales
        if (p.getPenales() != null
                && p.getPenales().getLocal() != null
                && p.getPenales().getVisitante() != null) {
            dto.penaltyWinner = p.getPenales().getLocal() > p.getPenales().getVisitante()
                    ? "LOCAL" : "VISITANTE";
        }

        return dto;
    }

    private static String mapearFase(String ronda) {
        if (ronda == null) return "GROUP";
        if (ronda.startsWith("Fase de Grupos")) return "GROUP";
        if ("Ronda de 16".equals(ronda) || "Treintaidosavos de Final".equals(ronda)) return "R32";
        if ("Octavos de Final".equals(ronda)) return "R16";
        if ("Cuartos de Final".equals(ronda)) return "QF";
        if ("Semifinales".equals(ronda)) return "SF";
        if ("Tercer Puesto".equals(ronda) || "Tercer y Cuarto Puesto".equals(ronda)) return "THIRD";
        if ("Final".equals(ronda)) return "FINAL";
        return "R32";
    }

    private static String mapearStatus(String estadoCorto) {
        if (estadoCorto == null) return "SCHEDULED";
        if ("NS".equals(estadoCorto)) return "SCHEDULED";
        if ("1H".equals(estadoCorto) || "HT".equals(estadoCorto) || "2H".equals(estadoCorto)
                || "ET".equals(estadoCorto) || "BT".equals(estadoCorto) || "P".equals(estadoCorto)
                || "LIVE".equals(estadoCorto)) return "LIVE";
        if ("FT".equals(estadoCorto) || "AET".equals(estadoCorto) || "PEN".equals(estadoCorto)
                || "AWD".equals(estadoCorto) || "WO".equals(estadoCorto)) return "FINISHED";
        return "SCHEDULED";
    }

    // ── Inner classes ─────────────────────────────────────────────────────

    public static class ResultDto {
        private Integer home;
        private Integer away;

        public ResultDto(Integer home, Integer away) {
            this.home = home;
            this.away = away;
        }

        public Integer getHome() { return home; }
        public Integer getAway() { return away; }
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public Long getHomeTeamId() { return homeTeamId; }
    public Long getAwayTeamId() { return awayTeamId; }
    public String getHomeTeamCode() { return homeTeamCode; }
    public String getAwayTeamCode() { return awayTeamCode; }
    public String getHomeTeamName() { return homeTeamName; }
    public String getAwayTeamName() { return awayTeamName; }
    public String getPhase() { return phase; }
    public String getGroupLetter() { return groupLetter; }
    public String getKickoffAt() { return kickoffAt; }
    public String getStatus() { return status; }
    public ResultDto getResult() { return result; }
    public ResultDto getResultRegulation() { return resultRegulation; }
    public String getPenaltyWinner() { return penaltyWinner; }
    public String getStadiumName() { return stadiumName; }
    public String getCity() { return city; }
}
