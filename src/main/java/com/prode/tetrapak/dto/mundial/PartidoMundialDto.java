package com.prode.tetrapak.dto.mundial;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PartidoMundialDto {

    private Long id;
    private String fecha;           // ISO 8601 con offset
    private Long timestampUnix;
    private String estadoLargo;
    private String estadoCorto;
    private Integer minutoJugado;
    private Integer tiempoAdicional;
    private String ronda;
    private Integer temporada;
    private String estadio;
    private String ciudad;
    private EquipoMundialDto equipoLocal;
    private EquipoMundialDto equipoVisitante;
    private String ganador;
    private Integer golesLocal;
    private Integer golesVisitante;
    private MarcadorMundialDto primerTiempo;
    private MarcadorMundialDto tiempoCompleto;
    private MarcadorMundialDto tiempoExtra;
    private MarcadorMundialDto penales;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public Long getTimestampUnix() { return timestampUnix; }
    public void setTimestampUnix(Long timestampUnix) { this.timestampUnix = timestampUnix; }
    public String getEstadoLargo() { return estadoLargo; }
    public void setEstadoLargo(String estadoLargo) { this.estadoLargo = estadoLargo; }
    public String getEstadoCorto() { return estadoCorto; }
    public void setEstadoCorto(String estadoCorto) { this.estadoCorto = estadoCorto; }
    public Integer getMinutoJugado() { return minutoJugado; }
    public void setMinutoJugado(Integer minutoJugado) { this.minutoJugado = minutoJugado; }
    public Integer getTiempoAdicional() { return tiempoAdicional; }
    public void setTiempoAdicional(Integer tiempoAdicional) { this.tiempoAdicional = tiempoAdicional; }
    public String getRonda() { return ronda; }
    public void setRonda(String ronda) { this.ronda = ronda; }
    public Integer getTemporada() { return temporada; }
    public void setTemporada(Integer temporada) { this.temporada = temporada; }
    public String getEstadio() { return estadio; }
    public void setEstadio(String estadio) { this.estadio = estadio; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public EquipoMundialDto getEquipoLocal() { return equipoLocal; }
    public void setEquipoLocal(EquipoMundialDto equipoLocal) { this.equipoLocal = equipoLocal; }
    public EquipoMundialDto getEquipoVisitante() { return equipoVisitante; }
    public void setEquipoVisitante(EquipoMundialDto equipoVisitante) { this.equipoVisitante = equipoVisitante; }
    public String getGanador() { return ganador; }
    public void setGanador(String ganador) { this.ganador = ganador; }
    public Integer getGolesLocal() { return golesLocal; }
    public void setGolesLocal(Integer golesLocal) { this.golesLocal = golesLocal; }
    public Integer getGolesVisitante() { return golesVisitante; }
    public void setGolesVisitante(Integer golesVisitante) { this.golesVisitante = golesVisitante; }
    public MarcadorMundialDto getPrimerTiempo() { return primerTiempo; }
    public void setPrimerTiempo(MarcadorMundialDto primerTiempo) { this.primerTiempo = primerTiempo; }
    public MarcadorMundialDto getTiempoCompleto() { return tiempoCompleto; }
    public void setTiempoCompleto(MarcadorMundialDto tiempoCompleto) { this.tiempoCompleto = tiempoCompleto; }
    public MarcadorMundialDto getTiempoExtra() { return tiempoExtra; }
    public void setTiempoExtra(MarcadorMundialDto tiempoExtra) { this.tiempoExtra = tiempoExtra; }
    public MarcadorMundialDto getPenales() { return penales; }
    public void setPenales(MarcadorMundialDto penales) { this.penales = penales; }
}
