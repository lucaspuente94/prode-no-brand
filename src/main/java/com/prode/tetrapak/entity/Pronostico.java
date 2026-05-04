package com.prode.tetrapak.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "pronosticos", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"usuario_id", "partido_id"})
})
public class Pronostico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /** ID del partido según la API del mundial */
    @Column(name = "partido_id", nullable = false)
    private Long partidoId;

    @Column(nullable = false)
    private Integer golesLocal;

    @Column(nullable = false)
    private Integer golesVisitante;

    /** LOCAL | VISITANTE — solo aplica en partidos eliminatorios con empate en 90' */
    @Column(length = 10)
    private String ganadorPenales;

    /** Momento de inicio del partido enviado por el cliente para validar que no empezó */
    private OffsetDateTime partidoKickoffAt;

    /**
     * Puntos otorgados después de que el partido terminó:
     * 3 = resultado exacto
     * 1 = acertó ganador/empate
     * 0 = falló
     * null = partido no terminó todavía
     */
    private Integer puntosOtorgados;

    private LocalDateTime evaluadoEn;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    private LocalDateTime actualizadoEn;

    @PrePersist
    protected void onCreate() {
        creadoEn = LocalDateTime.now();
        actualizadoEn = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        actualizadoEn = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Long getPartidoId() { return partidoId; }
    public void setPartidoId(Long partidoId) { this.partidoId = partidoId; }

    public Integer getGolesLocal() { return golesLocal; }
    public void setGolesLocal(Integer golesLocal) { this.golesLocal = golesLocal; }

    public Integer getGolesVisitante() { return golesVisitante; }
    public void setGolesVisitante(Integer golesVisitante) { this.golesVisitante = golesVisitante; }

    public String getGanadorPenales() { return ganadorPenales; }
    public void setGanadorPenales(String ganadorPenales) { this.ganadorPenales = ganadorPenales; }

    public OffsetDateTime getPartidoKickoffAt() { return partidoKickoffAt; }
    public void setPartidoKickoffAt(OffsetDateTime partidoKickoffAt) { this.partidoKickoffAt = partidoKickoffAt; }

    public Integer getPuntosOtorgados() { return puntosOtorgados; }
    public void setPuntosOtorgados(Integer puntosOtorgados) { this.puntosOtorgados = puntosOtorgados; }

    public LocalDateTime getEvaluadoEn() { return evaluadoEn; }
    public void setEvaluadoEn(LocalDateTime evaluadoEn) { this.evaluadoEn = evaluadoEn; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(LocalDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
