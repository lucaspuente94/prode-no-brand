package com.prode.tetrapak.dto.pronostico;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class PronosticoRequest {

    @NotNull
    private Long partidoId;

    @NotNull @Min(0) @Max(20)
    private Integer golesLocal;

    @NotNull @Min(0) @Max(20)
    private Integer golesVisitante;

    /** LOCAL | VISITANTE — opcional, solo en partidos de eliminación con empate */
    @Pattern(regexp = "^(LOCAL|VISITANTE)$", message = "ganadorPenales debe ser LOCAL o VISITANTE")
    private String ganadorPenales;

    /** ISO 8601 con offset — enviado por el cliente para validar que el partido no comenzó */
    private String kickoffAt;

    public Long getPartidoId() { return partidoId; }
    public void setPartidoId(Long partidoId) { this.partidoId = partidoId; }
    public Integer getGolesLocal() { return golesLocal; }
    public void setGolesLocal(Integer golesLocal) { this.golesLocal = golesLocal; }
    public Integer getGolesVisitante() { return golesVisitante; }
    public void setGolesVisitante(Integer golesVisitante) { this.golesVisitante = golesVisitante; }
    public String getGanadorPenales() { return ganadorPenales; }
    public void setGanadorPenales(String ganadorPenales) { this.ganadorPenales = ganadorPenales; }
    public String getKickoffAt() { return kickoffAt; }
    public void setKickoffAt(String kickoffAt) { this.kickoffAt = kickoffAt; }
}
