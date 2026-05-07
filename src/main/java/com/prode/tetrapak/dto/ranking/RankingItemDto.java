package com.prode.tetrapak.dto.ranking;

public class RankingItemDto {
    private int posicion;
    private Long userId;
    private String displayName;
    private String sector;
    private int totalPuntos;
    private int pronosticosExactos;    // >= 5 pts (incluye bonus penales)
    private int pronosticosGanador;    // >= 2 pts y < 5 (incluye bonus penales)
    private int pronosticosTotales;    // total pronósticos cargados (evaluados + pendientes)
    private Integer puntosPodio;       // null si no hay podio evaluado

    public int getPosicion() { return posicion; }
    public void setPosicion(int posicion) { this.posicion = posicion; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }
    public int getTotalPuntos() { return totalPuntos; }
    public void setTotalPuntos(int totalPuntos) { this.totalPuntos = totalPuntos; }
    public int getPronosticosExactos() { return pronosticosExactos; }
    public void setPronosticosExactos(int pronosticosExactos) { this.pronosticosExactos = pronosticosExactos; }
    public int getPronosticosGanador() { return pronosticosGanador; }
    public void setPronosticosGanador(int pronosticosGanador) { this.pronosticosGanador = pronosticosGanador; }
    public int getPronosticosTotales() { return pronosticosTotales; }
    public void setPronosticosTotales(int pronosticosTotales) { this.pronosticosTotales = pronosticosTotales; }
    public Integer getPuntosPodio() { return puntosPodio; }
    public void setPuntosPodio(Integer puntosPodio) { this.puntosPodio = puntosPodio; }
}
