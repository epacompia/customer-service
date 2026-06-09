package com.bcp.customer_service.infrastructure.adapter.in.web.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * DTO de response para cliente (HU-S1-01..04).
 * Alineado con schema CustomerResponse del contrato OpenAPI.
 */
@Data
@Builder
public class CustomerResponse {

    private String customerId;
    private String documentType;
    private String documentNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String residenceCountry;
    private String segment;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}

