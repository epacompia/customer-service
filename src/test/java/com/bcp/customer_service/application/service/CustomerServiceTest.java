package com.bcp.customer_service.application.service;

import com.bcp.customer_service.domain.exception.CustomerAlreadyExistsException;
import com.bcp.customer_service.domain.exception.CustomerNotFoundException;
import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.CustomerSegment;
import com.bcp.customer_service.domain.model.CustomerStatus;
import com.bcp.customer_service.domain.model.DocumentType;
import com.bcp.customer_service.domain.port.in.ChangeCustomerStatusUseCase;
import com.bcp.customer_service.domain.port.in.CreateCustomerUseCase;
import com.bcp.customer_service.domain.port.in.UpdateCustomerUseCase;
import com.bcp.customer_service.domain.port.out.CustomerRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepositoryPort repository;

    @InjectMocks
    private CustomerService service;

    private final CreateCustomerUseCase.CreateCustomerCommand createCmd =
            new CreateCustomerUseCase.CreateCustomerCommand(
                    DocumentType.DNI, "12345678", "Juan", "Perez",
                    "juan@email.com", "999888777", "PE", CustomerSegment.STANDARD);

    private final UpdateCustomerUseCase.UpdateCustomerCommand updateCmd =
            new UpdateCustomerUseCase.UpdateCustomerCommand(
                    "nuevo@email.com", "988777666", CustomerSegment.PREMIUM);

    private final UpdateCustomerUseCase.PatchContactCommand patchCmd =
            new UpdateCustomerUseCase.PatchContactCommand("nuevo@email.com", "988777666");

    private Customer createSampleCustomer() {
        return Customer.builder()
                .customerId("CUS-000001")
                .documentType(DocumentType.DNI)
                .documentNumber("12345678")
                .firstName("Juan")
                .lastName("Perez")
                .email("juan@email.com")
                .phone("999888777")
                .residenceCountry("PE")
                .segment(CustomerSegment.STANDARD)
                .status(CustomerStatus.ACTIVE)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    void createCustomer_whenValid_shouldReturnCustomer() {
        when(repository.existsByDocument(DocumentType.DNI, "12345678")).thenReturn(Mono.just(false));
        when(repository.save(any(Customer.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.createCustomer(createCmd))
                .assertNext(c -> {
                    assertThat(c.getCustomerId()).isNull();
                    assertThat(c.getStatus()).isEqualTo(CustomerStatus.ACTIVE);
                    assertThat(c.getDocumentNumber()).isEqualTo("12345678");
                })
                .verifyComplete();
    }

    @Test
    void createCustomer_whenDuplicate_shouldThrow409() {
        when(repository.existsByDocument(DocumentType.DNI, "12345678")).thenReturn(Mono.just(true));

        StepVerifier.create(service.createCustomer(createCmd))
                .expectError(CustomerAlreadyExistsException.class)
                .verify();
    }

    @Test
    void getCustomerById_whenFound_shouldReturnCustomer() {
        Customer customer = createSampleCustomer();
        when(repository.findById("CUS-000001")).thenReturn(Mono.just(customer));

        StepVerifier.create(service.getCustomerById("CUS-000001"))
                .assertNext(c -> assertThat(c.getCustomerId()).isEqualTo("CUS-000001"))
                .verifyComplete();
    }

    @Test
    void getCustomerById_whenNotFound_shouldThrow404() {
        when(repository.findById("INVALID")).thenReturn(Mono.empty());

        StepVerifier.create(service.getCustomerById("INVALID"))
                .expectError(CustomerNotFoundException.class)
                .verify();
    }

    @Test
    void getCustomerByDocument_whenFound_shouldReturnCustomer() {
        Customer customer = createSampleCustomer();
        when(repository.findByDocument(DocumentType.DNI, "12345678")).thenReturn(Mono.just(customer));

        StepVerifier.create(service.getCustomerByDocument(DocumentType.DNI, "12345678"))
                .assertNext(c -> assertThat(c.getDocumentNumber()).isEqualTo("12345678"))
                .verifyComplete();
    }

    @Test
    void getCustomerByDocument_whenNotFound_shouldThrow404() {
        when(repository.findByDocument(DocumentType.DNI, "00000000")).thenReturn(Mono.empty());

        StepVerifier.create(service.getCustomerByDocument(DocumentType.DNI, "00000000"))
                .expectError(CustomerNotFoundException.class)
                .verify();
    }

    @Test
    void updateCustomer_whenFound_shouldUpdateAndReturn() {
        Customer existing = createSampleCustomer();
        when(repository.findById("CUS-000001")).thenReturn(Mono.just(existing));
        when(repository.update(any(Customer.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.updateCustomer("CUS-000001", updateCmd))
                .assertNext(c -> {
                    assertThat(c.getEmail()).isEqualTo("nuevo@email.com");
                    assertThat(c.getSegment()).isEqualTo(CustomerSegment.PREMIUM);
                })
                .verifyComplete();
    }

    @Test
    void updateCustomer_whenNotFound_shouldThrow404() {
        when(repository.findById("INVALID")).thenReturn(Mono.empty());

        StepVerifier.create(service.updateCustomer("INVALID", updateCmd))
                .expectError(CustomerNotFoundException.class)
                .verify();
    }

    @Test
    void patchContact_whenFound_shouldUpdateContact() {
        Customer existing = createSampleCustomer();
        when(repository.findById("CUS-000001")).thenReturn(Mono.just(existing));
        when(repository.update(any(Customer.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.patchCustomerContact("CUS-000001", patchCmd))
                .assertNext(c -> assertThat(c.getEmail()).isEqualTo("nuevo@email.com"))
                .verifyComplete();
    }

    @Test
    void patchContact_whenNotFound_shouldThrow404() {
        when(repository.findById("INVALID")).thenReturn(Mono.empty());

        StepVerifier.create(service.patchCustomerContact("INVALID", patchCmd))
                .expectError(CustomerNotFoundException.class)
                .verify();
    }

    @Test
    void changeStatus_whenFound_shouldChangeAndReturnStatusResult() {
        Customer existing = createSampleCustomer();
        when(repository.findById("CUS-000001")).thenReturn(Mono.just(existing));
        when(repository.update(any(Customer.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.changeStatus("CUS-000001", CustomerStatus.BLOCKED, "KYC_PENDING"))
                .assertNext(r -> {
                    assertThat(r.customerId()).isEqualTo("CUS-000001");
                    assertThat(r.status()).isEqualTo(CustomerStatus.BLOCKED);
                })
                .verifyComplete();
    }

    @Test
    void changeStatus_whenNotFound_shouldThrow404() {
        when(repository.findById("INVALID")).thenReturn(Mono.empty());

        StepVerifier.create(service.changeStatus("INVALID", CustomerStatus.BLOCKED, "test"))
                .expectError(CustomerNotFoundException.class)
                .verify();
    }
}
