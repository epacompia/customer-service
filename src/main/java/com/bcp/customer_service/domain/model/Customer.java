package com.bcp.customer_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Aggregate root del dominio Customer.
 * Sin anotaciones de infraestructura — pureza hexagonal.
 * Solo expone getters; la mutación se realiza exclusivamente a través de métodos de dominio
 * (principios Tell Don't Ask y encapsulamiento).
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    private String customerId;
    private DocumentType documentType;
    private String documentNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String residenceCountry;
    private CustomerSegment segment;
    private CustomerStatus status;
    private String statusReason;
    private Instant createdAt;
    private Instant updatedAt;

    // ─── Métodos de dominio (HU-S1-04) ───────────────────────────────────────

    /**
     * Actualiza los datos de perfil del cliente (PUT completo).
     */
    public void updateProfile(String email, String phone, CustomerSegment segment) {
        this.email = email;
        this.phone = phone;
        this.segment = segment;
        this.updatedAt = Instant.now();
    }

    /**
     * Actualiza solo los datos de contacto del cliente (PATCH parcial).
     */
    public void updateContact(String email, String phone) {
        if (email != null) this.email = email;
        if (phone != null) this.phone = phone;
        this.updatedAt = Instant.now();
    }

    // ─── Métodos de dominio (HU-S1-05) ───────────────────────────────────────

    /**
     * Cambia el estado del cliente con una razón justificada.
     */
    public void changeStatus(CustomerStatus newStatus, String reason) {
        this.status = newStatus;
        this.statusReason = reason;
        this.updatedAt = Instant.now();
    }
}

