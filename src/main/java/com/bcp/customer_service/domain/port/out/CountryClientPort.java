package com.bcp.customer_service.domain.port.out;

import com.bcp.customer_service.domain.model.Country;
import reactor.core.publisher.Mono;

/**
 * Puerto de salida: contrato del cliente HTTP externo de países (restcountries.com).
 */
public interface CountryClientPort {

    Mono<Country> findByName(String countryName);

    Mono<Country> findByCode(String code);
}

