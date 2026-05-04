package com.prode.tetrapak.dto.partido;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;

/**
 * Partido con forma lista para consumir desde el frontend Vue.
 * Mapea el PartidoMundialDto a la estructura que espera el front.
 */
public class PartidoFrontDto {

    private Long id;

    /** GRUPOS | ELIMINACION */
    private String fase;

    /** Ej: "Fase de Grupos - Fecha 1", "Octavos de Final" */
    private String ronda;

    /** ISO 8601 */
    private String fechaHora;
    private Long timestampUnix;

    /** NO_INICIADO | EN_CURSO | FINALIZADO | POSTERGADO | CANCELADO */
    private String estado;

    /** "No Iniciado", "Primer Tiempo", "Finalizado", etc. */
    private String estadoTexto;

    private Integer minuto;
    private Integer tiempoAdicional;

    private String estadio;
    private String ciudad;

    private EquipoFrontDto equipoLocal;
    private EquipoFrontDto equipoVisitante;

    /** Resultado final. null si no terminó o no inició */
    private ResultadoDto resultado;

    /** LOCAL | VISITANTE | EMPATE | null */
    private String ganador;

    /** true = el partido aún no comenzó, se puede pronosticar */
    private boolean abierto;

    // ── Inner classes ─────────────────────────────────────────────────────

    public static class EquipoFrontDto {
        private Long id;
        private String nombre;
        private String codigo;   // Código FIFA 3 letras (ARG, BRA, MEX...)
        private String logo;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getCodigo() { return codigo; }
        public void setCodigo(String codigo) { this.codigo = codigo; }
        public String getLogo() { return logo; }
        public void setLogo(String logo) { this.logo = logo; }
    }

    public static class ResultadoDto {
        private Integer local;
        private Integer visitante;

        public ResultadoDto(Integer local, Integer visitante) {
            this.local = local;
            this.visitante = visitante;
        }

        public Integer getLocal() { return local; }
        public Integer getVisitante() { return visitante; }
    }

    // ── Factory ───────────────────────────────────────────────────────────

    public static PartidoFrontDto from(PartidoMundialDto m) {
        PartidoFrontDto dto = new PartidoFrontDto();
        dto.id = m.getId();
        dto.ronda = m.getRonda();
        dto.fechaHora = m.getFecha();
        dto.timestampUnix = m.getTimestampUnix();
        dto.estadoTexto = m.getEstadoLargo();
        dto.minuto = m.getMinutoJugado();
        dto.tiempoAdicional = m.getTiempoAdicional();
        dto.estadio = m.getEstadio();
        dto.ciudad = m.getCiudad();
        dto.ganador = m.getGanador();

        // Fase
        dto.fase = (m.getRonda() != null && m.getRonda().startsWith("Fase de Grupos"))
                ? "GRUPOS" : "ELIMINACION";

        // Estado normalizado para el front
        dto.estado = mapearEstado(m.getEstadoCorto());
        dto.abierto = "NO_INICIADO".equals(dto.estado);

        // Resultado (solo si hay goles)
        if (m.getGolesLocal() != null || m.getGolesVisitante() != null) {
            dto.resultado = new ResultadoDto(m.getGolesLocal(), m.getGolesVisitante());
        }

        // Equipos
        if (m.getEquipoLocal() != null) {
            dto.equipoLocal = mapearEquipo(m.getEquipoLocal());
        }
        if (m.getEquipoVisitante() != null) {
            dto.equipoVisitante = mapearEquipo(m.getEquipoVisitante());
        }

        return dto;
    }

    private static String mapearEstado(String estadoCorto) {
        if (estadoCorto == null) return "NO_INICIADO";
        return switch (estadoCorto) {
            case "NS"                               -> "NO_INICIADO";
            case "1H", "HT", "2H", "ET", "BT", "P", "LIVE" -> "EN_CURSO";
            case "FT", "AET", "PEN", "AWD", "WO"   -> "FINALIZADO";
            case "PST"                              -> "POSTERGADO";
            case "CANC"                             -> "CANCELADO";
            default                                 -> "NO_INICIADO";
        };
    }

    private static EquipoFrontDto mapearEquipo(com.prode.tetrapak.dto.mundial.EquipoMundialDto e) {
        EquipoFrontDto dto = new EquipoFrontDto();
        dto.id = e.getId();
        dto.nombre = e.getNombre();
        dto.logo = e.getLogo();
        dto.codigo = CodigoEquipoMapper.obtenerCodigo(e.getNombre(), e.getNombreOriginal());
        return dto;
    }

    // ── Getters ───────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public String getFase() { return fase; }
    public String getRonda() { return ronda; }
    public String getFechaHora() { return fechaHora; }
    public Long getTimestampUnix() { return timestampUnix; }
    public String getEstado() { return estado; }
    public String getEstadoTexto() { return estadoTexto; }
    public Integer getMinuto() { return minuto; }
    public Integer getTiempoAdicional() { return tiempoAdicional; }
    public String getEstadio() { return estadio; }
    public String getCiudad() { return ciudad; }
    public EquipoFrontDto getEquipoLocal() { return equipoLocal; }
    public EquipoFrontDto getEquipoVisitante() { return equipoVisitante; }
    public ResultadoDto getResultado() { return resultado; }
    public String getGanador() { return ganador; }
    public boolean isAbierto() { return abierto; }
}
