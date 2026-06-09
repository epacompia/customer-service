package com.bcp.customer_service.domain.port.in;

import com.bcp.customer_service.domain.model.Country;
import reactor.core.publisher.Mono;

/**
 * Puerto de entrada: catálogo de países (HU-S1-06).
 */
public interface GetCountryUseCase {

    Mono<Country> getCountryByName(String countryName);

    Mono<Country> getCountryByCode(String code);
}

