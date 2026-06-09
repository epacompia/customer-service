package com.bcp.customer_service.infrastructure.adapter.in.web.validation;

import com.bcp.customer_service.infrastructure.adapter.in.web.dto.request.PatchCustomerContactRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementación del validador @AtLeastOneNotBlank.
 * Valida que PatchCustomerContactRequest tenga al menos email o phone no nulo.
 */
public class AtLeastOneNotBlankValidator
        implements ConstraintValidator<AtLeastOneNotBlank, PatchCustomerContactRequest> {

    @Override
    public boolean isValid(PatchCustomerContactRequest request, ConstraintValidatorContext context) {
        if (request == null) return false;
        return (request.getEmail() != null && !request.getEmail().isBlank())
                || (request.getPhone() != null && !request.getPhone().isBlank());
    }
}

