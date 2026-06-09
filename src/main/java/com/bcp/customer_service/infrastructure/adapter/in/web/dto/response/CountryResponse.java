package com.bcp.customer_service.infrastructure.adapter.in.web.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO de response para catálogo de países (HU-S1-06).
 * Alineado con schema CountryResponse del contrato OpenAPI.
 */
@Data
@Builder
public class CountryResponse {

    private String name;
    private String code;
    private String capital;
    private List<String> currencies;
}

