package com.prode.tetrapak.dto.auth;

public class AuthResponse {
    private String token;
    private Long userId;
    private String email;
    private String displayName;
    private String sector;
    /** "USER" o "ADMIN" */
    private String role;

    public AuthResponse(String token, Long userId, String email, String displayName, String sector, String role) {
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.displayName = displayName;
        this.sector = sector;
        this.role = role;
    }

    public String getToken() { return token; }
    public Long getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public String getSector() { return sector; }
    public String getRole() { return role; }
}
