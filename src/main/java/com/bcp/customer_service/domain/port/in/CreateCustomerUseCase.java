package com.bcp.customer_service.domain.port.in;

import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.CustomerSegment;
import com.bcp.customer_service.domain.model.DocumentType;
import reactor.core.publisher.Mono;

/**
 * Puerto de entrada: casos de uso de creación de cliente (HU-S1-01).
 */
public interface CreateCustomerUseCase {

    Mono<Customer> createCustomer(CreateCustomerCommand command);

    record CreateCustomerCommand(
            DocumentType documentType,
            String documentNumber,
            String firstName,
            String lastName,
            String email,
            String phone,
            String residenceCountry,
            CustomerSegment segment
    ) {}
}

