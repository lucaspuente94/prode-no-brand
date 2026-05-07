package com.prode.tetrapak.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número de legajo (columna histórica en BD: nro_documento) */
    @Column(name = "nro_documento", unique = true, length = 20)
    private String nroLegajo;

    @Column(unique = true, nullable = false, length = 200)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 100)
    private String displayName;

    /** Gerencia o sector dentro de Tetra Pak */
    @Column(length = 100)
    private String sector;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true, length = 20)
    private UsuarioRole role = UsuarioRole.USER;

    /** null o true = activo, false = deshabilitado por admin */
    @Column(name = "activo")
    private Boolean activo = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @PrePersist
    protected void onCreate() {
        creadoEn = LocalDateTime.now();
        if (role == null) {
            role = UsuarioRole.USER;
        }
    }

    @PostLoad
    protected void onLoad() {
        if (role == null) {
            role = UsuarioRole.USER;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNroLegajo() { return nroLegajo; }
    public void setNroLegajo(String nroLegajo) { this.nroLegajo = nroLegajo; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public UsuarioRole getRole() { return role; }
    public void setRole(UsuarioRole role) { this.role = role; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public boolean isActivo() { return activo == null || activo; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
