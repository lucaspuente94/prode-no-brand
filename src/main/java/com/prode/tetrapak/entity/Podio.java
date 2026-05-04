package com.prode.tetrapak.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Pronóstico especial: el usuario elige qué selección llegará 1º, 2º y 3º.
 * Puntos: 10 / 5 / 3 cuando se conozca el resultado real.
 */
@Entity
@Table(name = "podio")
public class Podio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    /** ID del equipo elegido para el 1er puesto (API team id) */
    private Long primerEquipoId;

    /** ID del equipo elegido para el 2do puesto */
    private Long segundoEquipoId;

    /** ID del equipo elegido para el 3er puesto */
    private Long tercerEquipoId;

    /** Puntos otorgados por el podio (null hasta que finalice el torneo) */
    private Integer puntosOtorgados;

    private LocalDateTime actualizadoEn;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        actualizadoEn = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Long getPrimerEquipoId() { return primerEquipoId; }
    public void setPrimerEquipoId(Long primerEquipoId) { this.primerEquipoId = primerEquipoId; }

    public Long getSegundoEquipoId() { return segundoEquipoId; }
    public void setSegundoEquipoId(Long segundoEquipoId) { this.segundoEquipoId = segundoEquipoId; }

    public Long getTercerEquipoId() { return tercerEquipoId; }
    public void setTercerEquipoId(Long tercerEquipoId) { this.tercerEquipoId = tercerEquipoId; }

    public Integer getPuntosOtorgados() { return puntosOtorgados; }
    public void setPuntosOtorgados(Integer puntosOtorgados) { this.puntosOtorgados = puntosOtorgados; }

    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(LocalDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
