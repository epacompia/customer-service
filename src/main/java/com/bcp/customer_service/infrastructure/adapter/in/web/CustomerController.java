package com.bcp.customer_service.infrastructure.adapter.in.web;

import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.CustomerSegment;
import com.bcp.customer_service.domain.model.CustomerStatus;
import com.bcp.customer_service.domain.model.DocumentType;
import com.bcp.customer_service.domain.port.in.ChangeCustomerStatusUseCase;
import com.bcp.customer_service.domain.port.in.ChangeCustomerStatusUseCase.StatusResult;
import com.bcp.customer_service.domain.port.in.CreateCustomerUseCase;
import com.bcp.customer_service.domain.port.in.CreateCustomerUseCase.CreateCustomerCommand;
import com.bcp.customer_service.domain.port.in.GetCustomerUseCase;
import com.bcp.customer_service.domain.port.in.UpdateCustomerUseCase;
import com.bcp.customer_service.domain.port.in.UpdateCustomerUseCase.PatchContactCommand;
import com.bcp.customer_service.domain.port.in.UpdateCustomerUseCase.UpdateCustomerCommand;
import com.bcp.customer_service.infrastructure.adapter.in.web.dto.request.ChangeCustomerStatusRequest;
import com.bcp.customer_service.infrastructure.adapter.in.web.dto.request.CreateCustomerRequest;
import com.bcp.customer_service.infrastructure.adapter.in.web.dto.request.PatchCustomerContactRequest;
import com.bcp.customer_service.infrastructure.adapter.in.web.dto.request.UpdateCustomerRequest;
import com.bcp.customer_service.infrastructure.adapter.in.web.dto.response.CustomerResponse;
import com.bcp.customer_service.infrastructure.adapter.in.web.dto.response.CustomerStatusResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Adaptador de entrada REST para Customer.
 * Endpoints: HU-S1-01, HU-S1-02, HU-S1-03, HU-S1-04, HU-S1-05
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CreateCustomerUseCase createCustomerUseCase;
    private final GetCustomerUseCase getCustomerUseCase;
    private final UpdateCustomerUseCase updateCustomerUseCase;
    private final ChangeCustomerStatusUseCase changeCustomerStatusUseCase;

    // ─── POST /api/v1/customers  (HU-S1-01) ──────────────────────────────────
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        CreateCustomerCommand command = new CreateCustomerCommand(
                DocumentType.valueOf(request.getDocumentType()),
                request.getDocumentNumber(),
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getPhone(),
                request.getResidenceCountry(),
                CustomerSegment.valueOf(request.getSegment())
        );
        return createCustomerUseCase.createCustomer(command).map(this::toResponse);
    }

    // ─── GET /api/v1/customers/{customerId}  (HU-S1-02) ─────────────────────
    @GetMapping("/{customerId}")
    public Mono<CustomerResponse> getCustomerById(@PathVariable String customerId) {
        return getCustomerUseCase.getCustomerById(customerId).map(this::toResponse);
    }

    // ─── GET /api/v1/customers/document/{documentType}/{documentNumber}  (HU-S1-03) ─
    @GetMapping("/document/{documentType}/{documentNumber}")
    public Mono<CustomerResponse> getCustomerByDocument(
            @PathVariable String documentType,
            @PathVariable String documentNumber) {
        return getCustomerUseCase
                .getCustomerByDocument(DocumentType.valueOf(documentType), documentNumber)
                .map(this::toResponse);
    }

    // ─── PUT /api/v1/customers/{customerId}  (HU-S1-04) ─────────────────────
    @PutMapping("/{customerId}")
    public Mono<CustomerResponse> updateCustomer(
            @PathVariable String customerId,
            @Valid @RequestBody UpdateCustomerRequest request) {
        UpdateCustomerCommand command = new UpdateCustomerCommand(
                request.getEmail(),
                request.getPhone(),
                CustomerSegment.valueOf(request.getSegment())
        );
        return updateCustomerUseCase.updateCustomer(customerId, command).map(this::toResponse);
    }

    // ─── PATCH /api/v1/customers/{customerId}/contact  (HU-S1-04) ───────────
    @PatchMapping("/{customerId}/contact")
    public Mono<CustomerResponse> patchContact(
            @PathVariable String customerId,
            @Valid @RequestBody PatchCustomerContactRequest request) {
        PatchContactCommand command = new PatchContactCommand(request.getEmail(), request.getPhone());
        return updateCustomerUseCase.patchCustomerContact(customerId, command).map(this::toResponse);
    }

    // ─── PATCH /api/v1/customers/{customerId}/status  (HU-S1-05) ────────────
    @PatchMapping("/{customerId}/status")
    public Mono<CustomerStatusResponse> changeStatus(
            @PathVariable String customerId,
            @Valid @RequestBody ChangeCustomerStatusRequest request) {
        return changeCustomerStatusUseCase
                .changeStatus(customerId, CustomerStatus.valueOf(request.getStatus()), request.getReason())
                .map(this::toStatusResponse);
    }

    // ─── Mappers ─────────────────────────────────────────────────────────────

    private CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .customerId(customer.getCustomerId())
                .documentType(customer.getDocumentType().name())
                .documentNumber(customer.getDocumentNumber())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .residenceCountry(customer.getResidenceCountry())
                .segment(customer.getSegment().name())
                .status(customer.getStatus().name())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }

    private CustomerStatusResponse toStatusResponse(StatusResult result) {
        return CustomerStatusResponse.builder()
                .customerId(result.customerId())
                .status(result.status().name())
                .updatedAt(result.updatedAt())
                .build();
    }
}

