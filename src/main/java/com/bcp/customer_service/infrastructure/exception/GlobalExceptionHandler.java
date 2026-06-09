package com.bcp.customer_service.infrastructure.exception;

import com.bcp.customer_service.domain.exception.BusinessException;
import com.bcp.customer_service.domain.exception.CustomerAlreadyExistsException;
import com.bcp.customer_service.domain.exception.CustomerNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Manejador global de excepciones para WebFlux.
 * Traduce excepciones de dominio a respuestas HTTP estructuradas.
 * Usa ResponseEntity para evitar HttpStatus deprecados en Spring Boot 4.x.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ─── 404: Cliente no encontrado ───────────────────────────────────────────
    @ExceptionHandler(CustomerNotFoundException.class)
    public Mono<ResponseEntity<ApiErrorResponse>> handleNotFound(CustomerNotFoundException ex) {
        log.warn("Customer not found: {}", ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(buildError(ex.getCode(), ex.getMessage())));
    }

    // ─── 409: Cliente ya existe ────────────────────────────────────────────────
    @ExceptionHandler(CustomerAlreadyExistsException.class)
    public Mono<ResponseEntity<ApiErrorResponse>> handleConflict(CustomerAlreadyExistsException ex) {
        log.warn("Customer conflict: {}", ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT)
                .body(buildError(ex.getCode(), ex.getMessage())));
    }

    // ─── 400: Errores de validación Bean Validation ────────────────────────────
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ApiErrorResponse>> handleValidation(WebExchangeBindException ex) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("Validation error: {}", details);
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildError("VALIDATION_ERROR", details)));
    }

    // ─── 404: Ruta o recurso inexistente ───────────────────────────────────────
    @ExceptionHandler(NoResourceFoundException.class)
    public Mono<ResponseEntity<ApiErrorResponse>> handleNoResourceFound(NoResourceFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(buildError("RESOURCE_NOT_FOUND", "Recurso no encontrado")));
    }

    // ─── 400: Enums inválidos (IllegalArgumentException) ─────────────────────
    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<ApiErrorResponse>> handleIllegalArgument(IllegalArgumentException ex) {
        // SEGURIDAD: No exponer el mensaje interno de Java (ej: "No enum constant...")
        // Solo indicar que el valor enviado no es válido
        log.warn("Invalid enum value received: {}", ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildError("INVALID_VALUE",
                        "El valor enviado no es válido. Verifique los valores permitidos en la documentación.")));
    }

    // ─── 422: Errores de negocio genéricos ────────────────────────────────────
    @ExceptionHandler(BusinessException.class)
    public Mono<ResponseEntity<ApiErrorResponse>> handleBusiness(BusinessException ex) {
        log.error("Business error [{}]: {}", ex.getCode(), ex.getMessage());
        return Mono.just(ResponseEntity.status(422)
                .body(buildError(ex.getCode(), ex.getMessage())));
    }

    // ─── 500: Errores no controlados ──────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ApiErrorResponse>> handleGeneric(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildError("INTERNAL_ERROR", "Error interno del servidor")));
    }

    private ApiErrorResponse buildError(String code, String message) {
        return new ApiErrorResponse(code, message, Instant.now());
    }

    public record ApiErrorResponse(String code, String message, Instant timestamp) {}
}

