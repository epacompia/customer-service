package com.bcp.customer_service.domain.port.in;

import com.bcp.customer_service.domain.model.CustomerStatus;
import reactor.core.publisher.Mono;

/**
 * Puerto de entrada: cambio de estado del cliente (HU-S1-05).
 */
public interface ChangeCustomerStatusUseCase {

    Mono<StatusResult> changeStatus(String customerId, CustomerStatus newStatus, String reason);

    record StatusResult(
            String customerId,
            CustomerStatus status,
            java.time.Instant updatedAt
    ) {}
}

