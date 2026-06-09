package com.bcp.customer_service.domain.model;

import java.util.List;

/**
 * Modelo de dominio para País (catálogo externo).
 * Inmutable por diseño — Java 17 record garantiza encapsulamiento total.
 */
public record Country(
        String name,
        String code,
        String capital,
        List<String> currencies
) {}

