package com.bcp.customer_service.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de request para cambio de estado del cliente (HU-S1-05 PATCH).
 * SEGURIDAD: @Size(max) en reason previene payloads excesivamente grandes (overflow / DoS).
 */
@Data
public class ChangeCustomerStatusRequest {

    @NotNull(message = "status es obligatorio")
    @Pattern(regexp = "^(ACTIVE|INACTIVE|BLOCKED)$",
             message = "status debe ser uno de: ACTIVE, INACTIVE, BLOCKED")
    private String status;

    @NotBlank(message = "reason es obligatorio")
    @Size(max = 255, message = "reason no puede superar 255 caracteres")
    private String reason;
}

