package com.bcp.customer_service.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de request para registrar cliente (HU-S1-01).
 * Alineado con contrato OpenAPI: POST /api/v1/customers
 * SEGURIDAD: todos los campos con validaciones explícitas para prevenir inyección de datos.
 */
@Data
public class CreateCustomerRequest {

    @NotNull(message = "documentType es obligatorio")
    @Pattern(regexp = "^(DNI|CE|PASSPORT)$",
             message = "documentType debe ser uno de: DNI, CE, PASSPORT")
    private String documentType;

    @NotBlank(message = "documentNumber es obligatorio")
    @Size(min = 6, max = 20, message = "documentNumber debe tener entre 6 y 20 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9-]+$", message = "documentNumber solo admite letras, números y guiones")
    private String documentNumber;

    @NotBlank(message = "firstName es obligatorio")
    @Size(max = 100, message = "firstName no puede superar 100 caracteres")
    private String firstName;

    @NotBlank(message = "lastName es obligatorio")
    @Size(max = 100, message = "lastName no puede superar 100 caracteres")
    private String lastName;

    @NotBlank(message = "email es obligatorio")
    @Email(message = "email debe tener formato válido")
    @Size(max = 150, message = "email no puede superar 150 caracteres")
    private String email;

    @NotBlank(message = "phone es obligatorio")
    @Pattern(regexp = "^[+]?[0-9\\s\\-()]{7,20}$", message = "phone debe ser válido (7-20 caracteres, permite +, espacios, guiones, paréntesis)")
    private String phone;

    @NotBlank(message = "residenceCountry es obligatorio")
    @Pattern(regexp = "^[A-Z]{2}$", message = "residenceCountry debe ser código ISO alpha-2 (ej: PE)")
    private String residenceCountry;

    @NotNull(message = "segment es obligatorio")
    @Pattern(regexp = "^(STANDARD|PREMIUM)$",
             message = "segment debe ser uno de: STANDARD, PREMIUM")
    private String segment;
}

