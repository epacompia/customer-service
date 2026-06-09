package com.bcp.customer_service.domain.port.out;

import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.DocumentType;
import reactor.core.publisher.Mono;

/**
 * Puerto de salida: contrato que debe cumplir el adaptador de persistencia.
 */
public interface CustomerRepositoryPort {

    Mono<Customer> save(Customer customer);

    Mono<Customer> findById(String customerId);

    Mono<Customer> findByDocument(DocumentType documentType, String documentNumber);

    Mono<Boolean> existsByDocument(DocumentType documentType, String documentNumber);

    Mono<Customer> update(Customer customer);
}

