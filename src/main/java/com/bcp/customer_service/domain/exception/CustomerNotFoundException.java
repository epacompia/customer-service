package com.bcp.customer_service.domain.exception;

/**
 * HU-S1-02/03: 404 cuando el cliente no existe.
 */
public class CustomerNotFoundException extends BusinessException {

    public CustomerNotFoundException(String identifier) {
        super("CUSTOMER_NOT_FOUND", "Cliente no encontrado: " + identifier);
    }
}

