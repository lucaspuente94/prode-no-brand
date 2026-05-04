package com.prode.tetrapak.dto.mundial;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MarcadorMundialDto {
    private Integer local;
    private Integer visitante;

    public Integer getLocal() { return local; }
    public void setLocal(Integer local) { this.local = local; }
    public Integer getVisitante() { return visitante; }
    public void setVisitante(Integer visitante) { this.visitante = visitante; }
}
