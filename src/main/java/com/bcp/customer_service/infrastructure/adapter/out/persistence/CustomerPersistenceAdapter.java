package com.bcp.customer_service.infrastructure.adapter.out.persistence;

import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.CustomerSegment;
import com.bcp.customer_service.domain.model.CustomerStatus;
import com.bcp.customer_service.domain.model.DocumentType;
import com.bcp.customer_service.domain.port.out.CustomerRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Adaptador de salida: implementa CustomerRepositoryPort usando JPA con wrappers reactivos.
 * Traduce entre dominio y entidad de persistencia.
 * Usa Schedulers.boundedElastic() para ejecutar operaciones JPA bloqueantes de forma reactiva.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerPersistenceAdapter implements CustomerRepositoryPort {

    private final CustomerJpaRepository jpaRepository;

    @Override
    public Mono<Customer> save(Customer customer) {
        return Mono.fromCallable(() -> {
            CustomerEntity entity = toEntity(customer);
            entity.setCustomerId(java.util.UUID.randomUUID().toString().substring(0, 8));
            CustomerEntity saved = jpaRepository.save(entity);
            saved.setCustomerId(String.format("CUS-%06d", saved.getId()));
            return jpaRepository.save(saved);
        })
        .subscribeOn(Schedulers.boundedElastic())
        .map(this::toDomain);
    }

    @Override
    public Mono<Customer> update(Customer customer) {
        return Mono.fromCallable(() ->
            jpaRepository.findByCustomerId(customer.getCustomerId())
                .map(entity -> {
                    entity.setEmail(customer.getEmail());
                    entity.setPhone(customer.getPhone());
                    entity.setSegment(customer.getSegment().name());
                    entity.setStatus(customer.getStatus().name());
                    entity.setStatusReason(customer.getStatusReason());
                    entity.setUpdatedAt(customer.getUpdatedAt());
                    return jpaRepository.save(entity);
                })
                .orElse(null)
        )
        .subscribeOn(Schedulers.boundedElastic())
        .map(this::toDomain);
    }

    @Override
    public Mono<Customer> findById(String customerId) {
        return Mono.fromCallable(() ->
            jpaRepository.findByCustomerId(customerId).orElse(null)
        )
        .subscribeOn(Schedulers.boundedElastic())
        .map(this::toDomain);
    }

    @Override
    public Mono<Customer> findByDocument(DocumentType documentType, String documentNumber) {
        return Mono.fromCallable(() ->
            jpaRepository.findByDocumentTypeAndDocumentNumber(documentType.name(), documentNumber)
                .orElse(null)
        )
        .subscribeOn(Schedulers.boundedElastic())
        .map(this::toDomain);
    }

    @Override
    public Mono<Boolean> existsByDocument(DocumentType documentType, String documentNumber) {
        return Mono.fromCallable(() ->
            jpaRepository.existsByDocumentTypeAndDocumentNumber(documentType.name(), documentNumber)
        )
        .subscribeOn(Schedulers.boundedElastic());
    }

    // ─── Mappers Entity ↔ Domain ─────────────────────────────────────────────

    private CustomerEntity toEntity(Customer customer) {
        return CustomerEntity.builder()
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
                .statusReason(customer.getStatusReason())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }

    private Customer toDomain(CustomerEntity entity) {
        if (entity == null) return null;
        return Customer.builder()
                .customerId(entity.getCustomerId())
                .documentType(DocumentType.valueOf(entity.getDocumentType()))
                .documentNumber(entity.getDocumentNumber())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .residenceCountry(entity.getResidenceCountry())
                .segment(CustomerSegment.valueOf(entity.getSegment()))
                .status(CustomerStatus.valueOf(entity.getStatus()))
                .statusReason(entity.getStatusReason())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

}

