package com.prode.tetrapak.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/**
 * Formato estándar de error para todas las respuestas de error de la API.
 *
 * Ejemplo:
 * {
 *   "status": 409,
 *   "error": "Conflict",
 *   "mensaje": "El email ya está registrado",
 *   "timestamp": "2026-03-14T10:00:00Z"
 * }
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private int status;
    private String error;
    private String mensaje;
    private String timestamp;

    /** Sólo presente en errores de validación (@Valid): lista de campos con problema */
    private List<CampoError> campos;

    public ErrorResponse(int status, String error, String mensaje) {
        this.status = status;
        this.error = error;
        this.mensaje = mensaje;
        this.timestamp = Instant.now().toString();
    }

    public static class CampoError {
        private String campo;
        private String mensaje;

        public CampoError(String campo, String mensaje) {
            this.campo = campo;
            this.mensaje = mensaje;
        }

        public String getCampo() { return campo; }
        public String getMensaje() { return mensaje; }
    }

    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMensaje() { return mensaje; }
    public String getTimestamp() { return timestamp; }
    public List<CampoError> getCampos() { return campos; }
    public void setCampos(List<CampoError> campos) { this.campos = campos; }
}
