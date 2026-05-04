package com.prode.tetrapak.dto.pronostico;

import com.prode.tetrapak.entity.Pronostico;

public class PronosticoResponse {
    private Long id;
    private Long partidoId;
    private Integer golesLocal;
    private Integer golesVisitante;
    private String ganadorPenales;
    private Integer puntosOtorgados;
    private String evaluadoEn;

    public static PronosticoResponse from(Pronostico p) {
        PronosticoResponse dto = new PronosticoResponse();
        dto.id = p.getId();
        dto.partidoId = p.getPartidoId();
        dto.golesLocal = p.getGolesLocal();
        dto.golesVisitante = p.getGolesVisitante();
        dto.ganadorPenales = p.getGanadorPenales();
        dto.puntosOtorgados = p.getPuntosOtorgados();
        dto.evaluadoEn = p.getEvaluadoEn() != null ? p.getEvaluadoEn().toString() : null;
        return dto;
    }

    public Long getId() { return id; }
    public Long getPartidoId() { return partidoId; }
    public Integer getGolesLocal() { return golesLocal; }
    public Integer getGolesVisitante() { return golesVisitante; }
    public String getGanadorPenales() { return ganadorPenales; }
    public Integer getPuntosOtorgados() { return puntosOtorgados; }
    public String getEvaluadoEn() { return evaluadoEn; }
}
