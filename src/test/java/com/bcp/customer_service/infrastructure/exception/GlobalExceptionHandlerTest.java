package com.bcp.customer_service.infrastructure.exception;

import com.bcp.customer_service.domain.exception.BusinessException;
import com.bcp.customer_service.domain.exception.CustomerAlreadyExistsException;
import com.bcp.customer_service.domain.exception.CustomerNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleCustomerNotFound_shouldReturn404() {
        var ex = new CustomerNotFoundException("CUS-000001");

        StepVerifier.create(handler.handleNotFound(ex))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().code()).isEqualTo("CUSTOMER_NOT_FOUND");
                })
                .verifyComplete();
    }

    @Test
    void handleCustomerAlreadyExists_shouldReturn409() {
        var ex = new CustomerAlreadyExistsException("DNI", "12345678");

        StepVerifier.create(handler.handleConflict(ex))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().code()).isEqualTo("CUSTOMER_ALREADY_EXISTS");
                })
                .verifyComplete();
    }

    @Test
    void handleValidationError_shouldReturn400() {
        BindingResult bindingResult = new org.springframework.validation.BeanPropertyBindingResult(
                new Object(), "test");
        bindingResult.addError(new FieldError("test", "documentType", "documentType es obligatorio"));

        var ex = mock(WebExchangeBindException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        StepVerifier.create(handler.handleValidation(ex))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().code()).isEqualTo("VALIDATION_ERROR");
                })
                .verifyComplete();
    }

    @Test
    void handleGenericException_shouldReturn500() {
        var ex = new RuntimeException("Algo salió mal");

        StepVerifier.create(handler.handleGeneric(ex))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().code()).isEqualTo("INTERNAL_ERROR");
                })
                .verifyComplete();
    }

    @Test
    void handleBusinessException_shouldReturn422() {
        var ex = new BusinessException("BUSINESS_ERROR", "Regla de negocio violada") {};

        StepVerifier.create(handler.handleBusiness(ex))
                .assertNext(response -> {
                    assertThat(response.getStatusCode().value()).isEqualTo(422);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().code()).isEqualTo("BUSINESS_ERROR");
                })
                .verifyComplete();
    }

    @Test
    void handleIllegalArgument_shouldReturn400() {
        var ex = new IllegalArgumentException("No enum constant DNI.INVALID");

        StepVerifier.create(handler.handleIllegalArgument(ex))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().code()).isEqualTo("INVALID_VALUE");
                })
                .verifyComplete();
    }

    @Test
    void handleNoResourceFound_shouldReturn404() {
        var ex = new org.springframework.web.reactive.resource.NoResourceFoundException(
                null, "/api/v1/unknown");

        StepVerifier.create(handler.handleNoResourceFound(ex))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().code()).isEqualTo("RESOURCE_NOT_FOUND");
                })
                .verifyComplete();
    }
}
