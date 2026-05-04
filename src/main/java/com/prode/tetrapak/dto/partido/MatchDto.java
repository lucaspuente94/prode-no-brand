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

    /** null si no inició o no hay goles */
    private ResultDto result;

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

        if (p.getGolesLocal() != null || p.getGolesVisitante() != null) {
            dto.result = new ResultDto(p.getGolesLocal(), p.getGolesVisitante());
        }

        return dto;
    }

    private static String mapearFase(String ronda) {
        if (ronda == null) return "GROUP";
        if (ronda.startsWith("Fase de Grupos")) return "GROUP";
        return switch (ronda) {
            case "Ronda de 16", "Treintaidosavos de Final" -> "R32";
            case "Octavos de Final" -> "R16";
            case "Cuartos de Final" -> "QF";
            case "Semifinales" -> "SF";
            case "Tercer Puesto", "Tercer y Cuarto Puesto" -> "THIRD";
            case "Final" -> "FINAL";
            default -> "R32";
        };
    }

    private static String mapearStatus(String estadoCorto) {
        if (estadoCorto == null) return "SCHEDULED";
        return switch (estadoCorto) {
            case "NS" -> "SCHEDULED";
            case "1H", "HT", "2H", "ET", "BT", "P", "LIVE" -> "LIVE";
            case "FT", "AET", "PEN", "AWD", "WO" -> "FINISHED";
            default -> "SCHEDULED";
        };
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
    public String getStadiumName() { return stadiumName; }
    public String getCity() { return city; }
}
