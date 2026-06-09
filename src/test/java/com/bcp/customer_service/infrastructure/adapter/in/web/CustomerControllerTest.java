package com.bcp.customer_service.infrastructure.adapter.in.web;

import com.bcp.customer_service.domain.exception.CustomerAlreadyExistsException;
import com.bcp.customer_service.domain.exception.CustomerNotFoundException;
import com.bcp.customer_service.domain.model.Customer;
import com.bcp.customer_service.domain.model.CustomerSegment;
import com.bcp.customer_service.domain.model.CustomerStatus;
import com.bcp.customer_service.domain.model.DocumentType;
import com.bcp.customer_service.domain.port.in.ChangeCustomerStatusUseCase;
import com.bcp.customer_service.domain.port.in.CreateCustomerUseCase;
import com.bcp.customer_service.domain.port.in.GetCustomerUseCase;
import com.bcp.customer_service.domain.port.in.UpdateCustomerUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomerControllerTest {

    private WebTestClient webTestClient;

    private final CreateCustomerUseCase createCustomerUseCase = mock();
    private final GetCustomerUseCase getCustomerUseCase = mock();
    private final UpdateCustomerUseCase updateCustomerUseCase = mock();
    private final ChangeCustomerStatusUseCase changeCustomerStatusUseCase = mock();

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToController(
                        new CustomerController(createCustomerUseCase, getCustomerUseCase,
                                updateCustomerUseCase, changeCustomerStatusUseCase))
                .build();
    }

    private final Customer sampleCustomer = Customer.builder()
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

    @Test
    void createCustomer_whenValid_shouldReturn201() {
        when(createCustomerUseCase.createCustomer(any())).thenReturn(Mono.just(sampleCustomer));

        webTestClient.post().uri("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                            "documentType": "DNI",
                            "documentNumber": "12345678",
                            "firstName": "Juan",
                            "lastName": "Perez",
                            "email": "juan@email.com",
                            "phone": "999888777",
                            "residenceCountry": "PE",
                            "segment": "STANDARD"
                        }
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.customerId").isEqualTo("CUS-000001")
                .jsonPath("$.status").isEqualTo("ACTIVE");
    }

    @Test
    void getCustomerById_whenFound_shouldReturn200() {
        when(getCustomerUseCase.getCustomerById("CUS-000001")).thenReturn(Mono.just(sampleCustomer));

        webTestClient.get().uri("/api/v1/customers/CUS-000001")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.customerId").isEqualTo("CUS-000001");
    }

    @Test
    void getCustomerByDocument_whenFound_shouldReturn200() {
        when(getCustomerUseCase.getCustomerByDocument(DocumentType.DNI, "12345678"))
                .thenReturn(Mono.just(sampleCustomer));

        webTestClient.get().uri("/api/v1/customers/document/DNI/12345678")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.customerId").isEqualTo("CUS-000001");
    }

    @Test
    void updateCustomer_whenFound_shouldReturn200() {
        when(updateCustomerUseCase.updateCustomer(any(), any())).thenReturn(Mono.just(sampleCustomer));

        webTestClient.put().uri("/api/v1/customers/CUS-000001")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                            "email": "nuevo@email.com",
                            "phone": "988777666",
                            "segment": "PREMIUM"
                        }
                        """)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void patchContact_whenValid_shouldReturn200() {
        when(updateCustomerUseCase.patchCustomerContact(any(), any())).thenReturn(Mono.just(sampleCustomer));

        webTestClient.patch().uri("/api/v1/customers/CUS-000001/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                            "email": "nuevo@email.com"
                        }
                        """)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void changeStatus_whenFound_shouldReturn200() {
        when(changeCustomerStatusUseCase.changeStatus(any(), any(), any()))
                .thenReturn(Mono.just(new ChangeCustomerStatusUseCase.StatusResult(
                        "CUS-000001", CustomerStatus.BLOCKED, Instant.now())));

        webTestClient.patch().uri("/api/v1/customers/CUS-000001/status")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                            "status": "BLOCKED",
                            "reason": "KYC_PENDING"
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("BLOCKED");
    }
}
