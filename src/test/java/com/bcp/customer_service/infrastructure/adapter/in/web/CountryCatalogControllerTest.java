package com.bcp.customer_service.infrastructure.adapter.in.web;

import com.bcp.customer_service.domain.model.Country;
import com.bcp.customer_service.domain.port.in.GetCountryUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CountryCatalogControllerTest {

    private WebTestClient webTestClient;

    private final GetCountryUseCase getCountryUseCase = mock();

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToController(new CountryCatalogController(getCountryUseCase))
                .build();
    }

    private final Country peru = new Country("Peru", "PE", "Lima", List.of("PEN"));

    @Test
    void getCountryByName_whenFound_shouldReturn200() {
        when(getCountryUseCase.getCountryByName("Peru")).thenReturn(Mono.just(peru));

        webTestClient.get().uri("/api/v1/countries/name/Peru")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo("PE")
                .jsonPath("$.name").isEqualTo("Peru");
    }

    @Test
    void getCountryByCode_whenFound_shouldReturn200() {
        when(getCountryUseCase.getCountryByCode("PE")).thenReturn(Mono.just(peru));

        webTestClient.get().uri("/api/v1/countries/code/PE")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo("PE");
    }
}
