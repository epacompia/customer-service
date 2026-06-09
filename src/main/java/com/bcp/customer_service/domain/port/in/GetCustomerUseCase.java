package com.bcp.customer_service.domain.port.in;

import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.DocumentType;
import reactor.core.publisher.Mono;

/**
 * Puerto de entrada: consultas de cliente (HU-S1-02, HU-S1-03).
 */
public interface GetCustomerUseCase {

    Mono<Customer> getCustomerById(String customerId);

    Mono<Customer> getCustomerByDocument(DocumentType documentType, String documentNumber);
}

