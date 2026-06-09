package com.bcp.customer_service.application.service;

import com.bcp.customer_service.domain.exception.CustomerAlreadyExistsException;
import com.bcp.customer_service.domain.exception.CustomerNotFoundException;
import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.CustomerStatus;
import com.bcp.customer_service.domain.port.in.ChangeCustomerStatusUseCase;
import com.bcp.customer_service.domain.port.in.CreateCustomerUseCase;
import com.bcp.customer_service.domain.port.in.GetCustomerUseCase;
import com.bcp.customer_service.domain.port.in.UpdateCustomerUseCase;
import com.bcp.customer_service.domain.port.out.CustomerRepositoryPort;
import com.bcp.customer_service.domain.model.DocumentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Servicio de aplicación para la gestión de clientes.
 * Implementa todos los use cases del dominio Customer (HU-S1-01 al HU-S1-05).
 *
 * <p>SEGURIDAD PII: Los logs nunca exponen número de documento completo ni email.
 * Se usa enmascaramiento para cumplir con buenas prácticas de protección de datos.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService implements
        CreateCustomerUseCase,
        GetCustomerUseCase,
        UpdateCustomerUseCase,
        ChangeCustomerStatusUseCase {

    private final CustomerRepositoryPort customerRepository;

    // ─── HU-S1-01: Registrar cliente ─────────────────────────────────────────

    @Override
    public Mono<Customer> createCustomer(CreateCustomerCommand command) {
        // PII: no registrar número de documento en claro
        log.info("Creando cliente con documentType: {}, documentNumber: [{}***]",
                command.documentType(), maskDocument(command.documentNumber()));

        return customerRepository.existsByDocument(command.documentType(), command.documentNumber())
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new CustomerAlreadyExistsException(
                                command.documentType().name(), command.documentNumber()));
                    }
                    Customer newCustomer = Customer.builder()
                            .documentType(command.documentType())
                            .documentNumber(command.documentNumber())
                            .firstName(command.firstName())
                            .lastName(command.lastName())
                            .email(command.email())
                            .phone(command.phone())
                            .residenceCountry(command.residenceCountry())
                            .segment(command.segment())
                            .status(CustomerStatus.ACTIVE)
                            .createdAt(Instant.now())
                            .build();
                    return customerRepository.save(newCustomer);
                });
    }

    // ─── HU-S1-02: Consultar por ID ──────────────────────────────────────────

    @Override
    public Mono<Customer> getCustomerById(String customerId) {
        log.info("Consultando cliente por ID: {}", customerId);
        return customerRepository.findById(customerId)
                .switchIfEmpty(Mono.error(new CustomerNotFoundException(customerId)));
    }

    // ─── HU-S1-03: Consultar por documento ───────────────────────────────────

    @Override
    public Mono<Customer> getCustomerByDocument(DocumentType documentType, String documentNumber) {
        // PII: no registrar número de documento en claro
        log.info("Consultando cliente por documento: {} - [{}***]",
                documentType, maskDocument(documentNumber));
        return customerRepository.findByDocument(documentType, documentNumber)
                .switchIfEmpty(Mono.error(new CustomerNotFoundException(documentType + "-MASKED")));
    }

    // ─── HU-S1-04: Actualizar cliente (PUT) ──────────────────────────────────

    @Override
    public Mono<Customer> updateCustomer(String customerId, UpdateCustomerCommand command) {
        log.info("Actualizando cliente: {}", customerId);
        return customerRepository.findById(customerId)
                .switchIfEmpty(Mono.error(new CustomerNotFoundException(customerId)))
                .flatMap(existing -> {
                    existing.updateProfile(command.email(), command.phone(), command.segment());
                    return customerRepository.update(existing);
                });
    }

    // ─── HU-S1-04: Actualizar contacto (PATCH) ───────────────────────────────

    @Override
    public Mono<Customer> patchCustomerContact(String customerId, PatchContactCommand command) {
        log.info("Actualizando contacto del cliente: {}", customerId);
        return customerRepository.findById(customerId)
                .switchIfEmpty(Mono.error(new CustomerNotFoundException(customerId)))
                .flatMap(existing -> {
                    existing.updateContact(command.email(), command.phone());
                    return customerRepository.update(existing);
                });
    }

    // ─── HU-S1-05: Cambiar estado ────────────────────────────────────────────

    @Override
    public Mono<StatusResult> changeStatus(String customerId, CustomerStatus newStatus, String reason) {
        log.info("Cambiando estado del cliente {} a {}", customerId, newStatus);
        return customerRepository.findById(customerId)
                .switchIfEmpty(Mono.error(new CustomerNotFoundException(customerId)))
                .flatMap(existing -> {
                    existing.changeStatus(newStatus, reason);
                    return customerRepository.update(existing);
                })
                .map(updated -> new StatusResult(
                        updated.getCustomerId(),
                        updated.getStatus(),
                        updated.getUpdatedAt()
                ));
    }

    // ─── Utilidades privadas ─────────────────────────────────────────────────

    /**
     * Enmascara un número de documento para logs: muestra solo los primeros 3 caracteres.
     * Ejemplo: "12345678" → "123***"
     */
    private String maskDocument(String documentNumber) {
        if (documentNumber == null || documentNumber.length() <= 3) return "***";
        return documentNumber.substring(0, 3) + "***";
    }
}

