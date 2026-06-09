package com.bcp.customer_service.infrastructure.adapter.in.web;

import com.bcp.customer_service.domain.model.Country;
import com.bcp.customer_service.domain.port.in.GetCountryUseCase;
import com.bcp.customer_service.infrastructure.adapter.in.web.dto.response.CountryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Adaptador de entrada REST para catálogo de países.
 * HU-S1-06: GET /api/v1/countries/...
 */
@Slf4j
@RestController
@RequestMapping({"/api/v1/countries", "/api/v1/catalog/countries"})
@RequiredArgsConstructor
public class CountryCatalogController {

    private final GetCountryUseCase getCountryUseCase;

    // ─── GET /api/v1/countries/name/{countryName} ────────────────────────────
    @GetMapping("/name/{countryName}")
    public Mono<CountryResponse> getByName(@PathVariable String countryName) {
        return getCountryUseCase.getCountryByName(countryName).map(this::toResponse);
    }

    // ─── GET /api/v1/countries/code/{code} ───────────────────────────────────
    @GetMapping("/code/{code}")
    public Mono<CountryResponse> getByCode(@PathVariable String code) {
        return getCountryUseCase.getCountryByCode(code).map(this::toResponse);
    }

    // ─── Mapper ──────────────────────────────────────────────────────────────

    private CountryResponse toResponse(Country country) {
        return CountryResponse.builder()
                .name(country.name())
                .code(country.code())
                .capital(country.capital())
                .currencies(country.currencies())
                .build();
    }
}

