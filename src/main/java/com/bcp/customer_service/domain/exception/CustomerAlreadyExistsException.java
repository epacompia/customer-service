package com.bcp.customer_service.domain.exception;

/**
 * HU-S1-01: 409 cuando ya existe un cliente con el mismo documento.
 */
public class CustomerAlreadyExistsException extends BusinessException {

    public CustomerAlreadyExistsException(String documentType, String documentNumber) {
        super("CUSTOMER_ALREADY_EXISTS",
                "Ya existe un cliente con documento " + documentType + " - " + documentNumber);
    }
}

