package com.bcp.customer_service.domain.exception;

/**
 * Excepción para fallos al consultar proveedor externo de países.
 */
public class CountryProviderException extends BusinessException {

    public CountryProviderException(String detail) {
        super("COUNTRY_PROVIDER_ERROR", "Error al consultar proveedor de países: " + detail);
    }
}

