package com.bcp.customer_service.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Entidad JPA para persistencia de clientes.
 * Mapeada a la tabla 'customers' en MySQL.
 * Hibernate genera automáticamente la tabla y sus índices.
 * El acceso se realiza mediante JPA con wrappers reactivos para mantener programación reactiva.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "customers", indexes = {
        @Index(name = "idx_customer_id", columnList = "customer_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_customer_id", columnNames = "customer_id"),
        @UniqueConstraint(name = "uq_customer_document", columnNames = {"document_type", "document_number"})
})
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", length = 20, nullable = false, unique = true)
    private String customerId;

    @Column(name = "document_type", length = 30, nullable = false)
    private String documentType;

    @Column(name = "document_number", length = 30, nullable = false)
    private String documentNumber;

    @Column(name = "first_name", length = 100, nullable = false)
    private String firstName;

    @Column(name = "last_name", length = 100, nullable = false)
    private String lastName;

    @Column(name = "email", length = 150, nullable = false)
    private String email;

    @Column(name = "phone", length = 20, nullable = false)
    private String phone;

    @Column(name = "residence_country", length = 5, nullable = false)
    private String residenceCountry;

    @Column(name = "segment", length = 20, nullable = false)
    private String segment;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "status_reason", length = 255)
    private String statusReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}


