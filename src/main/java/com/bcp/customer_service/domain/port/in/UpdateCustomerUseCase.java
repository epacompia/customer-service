package com.bcp.customer_service.domain.port.in;

import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.CustomerSegment;
import reactor.core.publisher.Mono;

/**
 * Puerto de entrada: actualización de cliente (HU-S1-04).
 */
public interface UpdateCustomerUseCase {

    Mono<Customer> updateCustomer(String customerId, UpdateCustomerCommand command);

    Mono<Customer> patchCustomerContact(String customerId, PatchContactCommand command);

    record UpdateCustomerCommand(
            String email,
            String phone,
            CustomerSegment segment
    ) {}

    record PatchContactCommand(
            String email,
            String phone
    ) {}
}

