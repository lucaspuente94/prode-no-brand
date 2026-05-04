package com.prode.tetrapak.dto.mundial;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipoMundialDto {
    private Long id;
    private String nombre;
    private String nombreOriginal;
    private String logo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getNombreOriginal() { return nombreOriginal; }
    public void setNombreOriginal(String nombreOriginal) { this.nombreOriginal = nombreOriginal; }
    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }
}
