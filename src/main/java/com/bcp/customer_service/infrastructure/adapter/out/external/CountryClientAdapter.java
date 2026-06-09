package com.bcp.customer_service.infrastructure.adapter.out.external;

import com.bcp.customer_service.domain.exception.CountryProviderException;
import com.bcp.customer_service.domain.model.Country;
import com.bcp.customer_service.domain.port.out.CountryClientPort;
import com.bcp.customer_service.infrastructure.adapter.out.external.dto.RestCountriesResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador de salida: cliente HTTP para restcountries.com.
 * HU-S1-06: integración externa con manejo de errores y timeout.
 */
@Slf4j
@Component
public class CountryClientAdapter implements CountryClientPort {

    private final WebClient restCountriesWebClient;

    public CountryClientAdapter(@Qualifier("restCountriesWebClient") WebClient restCountriesWebClient) {
        this.restCountriesWebClient = restCountriesWebClient;
    }

    @Override
    public Mono<Country> findByName(String countryName) {
        log.info("Consultando restcountries por nombre: {}", countryName);
        return restCountriesWebClient.get()
                .uri("/name/{name}", countryName)
                .retrieve()
                .bodyToFlux(RestCountriesResponse.class)
                .next()
                .map(this::toDomain)
                .onErrorMap(WebClientResponseException.NotFound.class,
                        ex -> new CountryProviderException("País no encontrado: " + countryName))
                .onErrorMap(ex -> !(ex instanceof CountryProviderException),
                        ex -> new CountryProviderException(ex.getMessage()));
    }

    @Override
    public Mono<Country> findByCode(String code) {
        log.info("Consultando restcountries por código: {}", code);
        return restCountriesWebClient.get()
                .uri("/alpha/{code}", code)
                .retrieve()
                .bodyToFlux(RestCountriesResponse.class)
                .next()
                .map(this::toDomain)
                .onErrorMap(WebClientResponseException.NotFound.class,
                        ex -> new CountryProviderException("País no encontrado con código: " + code))
                .onErrorMap(ex -> !(ex instanceof CountryProviderException),
                        ex -> new CountryProviderException(ex.getMessage()));
    }

    // ─── Mapper DTO → Domain ─────────────────────────────────────────────────

    private Country toDomain(RestCountriesResponse dto) {
        String name = dto.getName() != null ? dto.getName().getCommon() : "N/A";
        String capital = (dto.getCapital() != null && !dto.getCapital().isEmpty())
                ? dto.getCapital().get(0) : null;
        List<String> currencies = dto.getCurrencies() != null
                ? new ArrayList<>(dto.getCurrencies().keySet()) : List.of();

        return new Country(name, dto.getCca2(), capital, currencies);
    }
}

