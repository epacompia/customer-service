package com.bcp.customer_service.infrastructure.adapter.out.external.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * DTO de respuesta del proveedor externo restcountries.com.
 * Mapeado desde el array JSON que devuelve la API.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RestCountriesResponse {

    private RestCountriesName name;
    private String cca2;
    private List<String> capital;
    private Map<String, Object> currencies;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RestCountriesName {
        private String common;
        private String official;
    }
}

