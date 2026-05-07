package com.prode.tetrapak.dto.admin;

public class AdminUsuarioListItemDto {

    private Long id;
    private String nroLegajo;
    private String email;
    private String displayName;
    private String sector;
    private String role;
    private boolean activo;

    public AdminUsuarioListItemDto(Long id, String nroLegajo, String email, String displayName,
                                   String sector, String role, boolean activo) {
        this.id = id;
        this.nroLegajo = nroLegajo;
        this.email = email;
        this.displayName = displayName;
        this.sector = sector;
        this.role = role;
        this.activo = activo;
    }

    public Long getId() { return id; }
    public String getNroLegajo() { return nroLegajo; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public String getSector() { return sector; }
    public String getRole() { return role; }
    public boolean isActivo() { return activo; }
}
