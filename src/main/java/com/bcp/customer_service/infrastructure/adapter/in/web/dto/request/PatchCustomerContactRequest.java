package com.bcp.customer_service.infrastructure.adapter.in.web.dto.request;

import com.bcp.customer_service.infrastructure.adapter.in.web.validation.AtLeastOneNotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * DTO de request para actualización parcial de contacto (HU-S1-04 PATCH).
 * Campos opcionales, pero al menos uno debe venir con valor.
 * SEGURIDAD: validación custom @AtLeastOneNotBlank evita PATCH vacíos sin sentido.
 */
@Data
@AtLeastOneNotBlank
public class PatchCustomerContactRequest {

    @Email(message = "email debe tener formato válido")
    private String email;

    @Pattern(regexp = "^[+]?[0-9\\s\\-()]{7,20}$", message = "phone debe ser válido (7-20 caracteres, permite +, espacios, guiones, paréntesis)")
    private String phone;
}

