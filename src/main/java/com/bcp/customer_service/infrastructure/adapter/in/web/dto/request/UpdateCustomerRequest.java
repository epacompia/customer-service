package com.bcp.customer_service.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de request para actualización completa de cliente (HU-S1-04 PUT).
 * SEGURIDAD: validaciones de formato en todos los campos para prevenir input inválido.
 */
@Data
public class UpdateCustomerRequest {

    @NotBlank(message = "email es obligatorio")
    @Email(message = "email debe tener formato válido")
    @Size(max = 150, message = "email no puede superar 150 caracteres")
    private String email;

    @NotBlank(message = "phone es obligatorio")
    @Pattern(regexp = "^[+]?[0-9\\s\\-()]{7,20}$", message = "phone debe ser válido (7-20 caracteres, permite +, espacios, guiones, paréntesis)")
    private String phone;

    @NotNull(message = "segment es obligatorio")
    @Pattern(regexp = "^(STANDARD|PREMIUM)$",
             message = "segment debe ser uno de: STANDARD, PREMIUM")
    private String segment;
}

