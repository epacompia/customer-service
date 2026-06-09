package com.bcp.customer_service.infrastructure.adapter.in.web.validation;

import com.bcp.customer_service.infrastructure.adapter.in.web.dto.request.PatchCustomerContactRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AtLeastOneNotBlankValidatorTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void whenBothFieldsBlank_shouldFail() {
        var request = new PatchCustomerContactRequest();
        request.setEmail("");
        request.setPhone("");
        Set<ConstraintViolation<PatchCustomerContactRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
    }

    @Test
    void whenBothFieldsNull_shouldFail() {
        var request = new PatchCustomerContactRequest();
        Set<ConstraintViolation<PatchCustomerContactRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
    }

    @Test
    void whenEmailProvided_shouldPass() {
        var request = new PatchCustomerContactRequest();
        request.setEmail("test@email.com");
        Set<ConstraintViolation<PatchCustomerContactRequest>> violations = validator.validate(request);
        assertThat(violations).isEmpty();
    }

    @Test
    void whenPhoneProvided_shouldPass() {
        var request = new PatchCustomerContactRequest();
        request.setPhone("999888777");
        Set<ConstraintViolation<PatchCustomerContactRequest>> violations = validator.validate(request);
        assertThat(violations).isEmpty();
    }
}
