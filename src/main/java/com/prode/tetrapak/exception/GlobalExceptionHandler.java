package com.prode.tetrapak.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Maneja todas las excepciones de la API y devuelve respuestas consistentes con ErrorResponse.
 *
 * Casos cubiertos:
 *  - ResponseStatusException  → errores de negocio (401, 403, 404, 409, 503...)
 *  - MethodArgumentNotValidException → fallo de @Valid con detalle por campo
 *  - Exception                → cualquier error inesperado → 500
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Errores de negocio lanzados explícitamente con ResponseStatusException */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException ex) {
        int status = ex.getStatusCode().value();
        String errorName = HttpStatus.resolve(status) != null
                ? HttpStatus.resolve(status).getReasonPhrase()
                : "Error";

        // 4xx → WARN, 5xx → ERROR
        if (status >= 500) {
            log.error("[{}] {}", status, ex.getReason(), ex);
        } else {
            log.warn("[{}] {}", status, ex.getReason());
        }

        return ResponseEntity
                .status(status)
                .body(new ErrorResponse(status, errorName, ex.getReason()));
    }

    /** Errores de validación de campos (@Valid / @NotBlank / @Email / @Size...) */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<ErrorResponse.CampoError> campos = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> new ErrorResponse.CampoError(fe.getField(), fe.getDefaultMessage()))
                .collect(Collectors.toList());

        String resumen = campos.stream()
                .map(c -> c.getCampo() + ": " + c.getMensaje())
                .collect(Collectors.joining(", "));

        log.warn("[400] Validación fallida — {}", resumen);

        ErrorResponse body = new ErrorResponse(400, "Bad Request", "Datos de entrada inválidos");
        body.setCampos(campos);
        return ResponseEntity.badRequest().body(body);
    }

    /** Cualquier excepción no controlada → 500 con log de stack trace completo */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("[500] Error inesperado: {}", ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(500, "Internal Server Error",
                        "Ocurrió un error inesperado. Revisá los logs del servidor."));
    }
}
