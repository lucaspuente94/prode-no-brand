package com.prode.tetrapak.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios_habilitados")
public class UsuarioHabilitado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número de legajo permitido en whitelist (columna histórica en BD: nro_documento) */
    @Column(name = "nro_documento", unique = true, nullable = false, length = 20)
    private String nroLegajo;

    @Column(unique = true, nullable = false, length = 200)
    private String email;

    /** Gerencia o sector asignado al usuario habilitado */
    @Column(nullable = false, length = 100)
    private String sector;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNroLegajo() { return nroLegajo; }
    public void setNroLegajo(String nroLegajo) { this.nroLegajo = nroLegajo; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }
}
