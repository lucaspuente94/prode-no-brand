package com.prode.tetrapak.dto.stats;

public class UserStatsResponse {

    private int totalPuntos;        // puntos de partidos + podio
    private int exactos;            // pronósticos con >= 5 pts
    private int acertados;          // pronósticos con 2-4 pts (ganador/empate correcto)
    private int errados;            // evaluados con 0 pts
    private int totalPronosticos;   // todos los pronósticos cargados (evaluados + pendientes)

    public int getTotalPuntos()      { return totalPuntos; }
    public void setTotalPuntos(int v){ this.totalPuntos = v; }

    public int getExactos()          { return exactos; }
    public void setExactos(int v)    { this.exactos = v; }

    public int getAcertados()        { return acertados; }
    public void setAcertados(int v)  { this.acertados = v; }

    public int getErrados()          { return errados; }
    public void setErrados(int v)    { this.errados = v; }

    public int getTotalPronosticos()      { return totalPronosticos; }
    public void setTotalPronosticos(int v){ this.totalPronosticos = v; }
}
