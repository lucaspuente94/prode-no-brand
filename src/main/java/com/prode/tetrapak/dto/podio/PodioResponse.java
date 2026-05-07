package com.prode.tetrapak.dto.podio;

public class PodioResponse {

    private Long firstId;
    private Long secondId;
    private Long thirdId;
    private Integer puntosOtorgados;

    public PodioResponse(Long firstId, Long secondId, Long thirdId, Integer puntosOtorgados) {
        this.firstId = firstId;
        this.secondId = secondId;
        this.thirdId = thirdId;
        this.puntosOtorgados = puntosOtorgados;
    }

    public Long getFirstId() { return firstId; }
    public Long getSecondId() { return secondId; }
    public Long getThirdId() { return thirdId; }
    public Integer getPuntosOtorgados() { return puntosOtorgados; }
}
