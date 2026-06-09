package com.bcp.customer_service.infrastructure.adapter.in.web.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * DTO de response para cambio de estado (HU-S1-05).
 * Alineado con schema CustomerStatusResponse del contrato OpenAPI.
 */
@Data
@Builder
public class CustomerStatusResponse {

    private String customerId;
    private String status;
    private Instant updatedAt;
}

