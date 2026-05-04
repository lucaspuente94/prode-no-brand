package com.prode.tetrapak.dto.mundial;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ResumenMundialDto {

    private Integer temporada;
    private String ultimaActualizacion;
    private List<EquipoMundialDto> equipos;
    private List<FaseMundialDto> fases;
    private PartidosAgrupadosDto partidos;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FaseMundialDto {
        private String nombre;
        private int orden;
        private int totalPartidos;
        private int finalizados;
        private List<PartidoMundialDto> partidos;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public int getOrden() { return orden; }
        public void setOrden(int orden) { this.orden = orden; }
        public int getTotalPartidos() { return totalPartidos; }
        public void setTotalPartidos(int totalPartidos) { this.totalPartidos = totalPartidos; }
        public int getFinalizados() { return finalizados; }
        public void setFinalizados(int finalizados) { this.finalizados = finalizados; }
        public List<PartidoMundialDto> getPartidos() { return partidos; }
        public void setPartidos(List<PartidoMundialDto> partidos) { this.partidos = partidos; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PartidosAgrupadosDto {
        private List<PartidoMundialDto> todos;
        private List<PartidoMundialDto> enCurso;
        private List<PartidoMundialDto> proximos;
        private List<PartidoMundialDto> finalizados;

        public List<PartidoMundialDto> getTodos() { return todos; }
        public void setTodos(List<PartidoMundialDto> todos) { this.todos = todos; }
        public List<PartidoMundialDto> getEnCurso() { return enCurso; }
        public void setEnCurso(List<PartidoMundialDto> enCurso) { this.enCurso = enCurso; }
        public List<PartidoMundialDto> getProximos() { return proximos; }
        public void setProximos(List<PartidoMundialDto> proximos) { this.proximos = proximos; }
        public List<PartidoMundialDto> getFinalizados() { return finalizados; }
        public void setFinalizados(List<PartidoMundialDto> finalizados) { this.finalizados = finalizados; }
    }

    public Integer getTemporada() { return temporada; }
    public void setTemporada(Integer temporada) { this.temporada = temporada; }
    public String getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(String ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }
    public List<EquipoMundialDto> getEquipos() { return equipos; }
    public void setEquipos(List<EquipoMundialDto> equipos) { this.equipos = equipos; }
    public List<FaseMundialDto> getFases() { return fases; }
    public void setFases(List<FaseMundialDto> fases) { this.fases = fases; }
    public PartidosAgrupadosDto getPartidos() { return partidos; }
    public void setPartidos(PartidosAgrupadosDto partidos) { this.partidos = partidos; }
}
