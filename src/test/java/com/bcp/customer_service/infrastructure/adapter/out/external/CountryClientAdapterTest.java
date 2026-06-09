package com.bcp.customer_service.infrastructure.adapter.out.external;

import com.bcp.customer_service.domain.exception.CountryProviderException;
import com.bcp.customer_service.domain.model.Country;
import com.bcp.customer_service.infrastructure.adapter.out.external.dto.RestCountriesResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CountryClientAdapterTest {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private RestCountriesResponse createPeruResponse() {
        RestCountriesResponse resp = new RestCountriesResponse();
        RestCountriesResponse.RestCountriesName name = new RestCountriesResponse.RestCountriesName();
        name.setCommon("Peru");
        name.setOfficial("Republic of Peru");
        resp.setName(name);
        resp.setCca2("PE");
        resp.setCapital(List.of("Lima"));
        resp.setCurrencies(Map.of("PEN", Map.of("name", "Peruvian sol", "symbol", "S/")));
        return resp;
    }

    @Test
    void findByName_whenFound_shouldMapToCountry() throws Exception {
        String json = objectMapper.writeValueAsString(List.of(createPeruResponse()));

        ExchangeFunction exchangeFunction = request -> Mono.just(
                ClientResponse.create(HttpStatus.OK)
                        .header("Content-Type", "application/json")
                        .body(json)
                        .build()
        );

        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:9999")
                .exchangeFunction(exchangeFunction)
                .build();

        CountryClientAdapter adapter = new CountryClientAdapter(webClient);

        StepVerifier.create(adapter.findByName("Peru"))
                .assertNext(country -> {
                    assertThat(country.name()).isEqualTo("Peru");
                    assertThat(country.code()).isEqualTo("PE");
                    assertThat(country.capital()).isEqualTo("Lima");
                    assertThat(country.currencies()).containsExactly("PEN");
                })
                .verifyComplete();
    }

    @Test
    void findByCode_whenFound_shouldMapToCountry() throws Exception {
        String json = objectMapper.writeValueAsString(List.of(createPeruResponse()));

        ExchangeFunction exchangeFunction = request -> Mono.just(
                ClientResponse.create(HttpStatus.OK)
                        .header("Content-Type", "application/json")
                        .body(json)
                        .build()
        );

        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:9999")
                .exchangeFunction(exchangeFunction)
                .build();

        CountryClientAdapter adapter = new CountryClientAdapter(webClient);

        StepVerifier.create(adapter.findByCode("PE"))
                .assertNext(country -> assertThat(country.code()).isEqualTo("PE"))
                .verifyComplete();
    }

    @Test
    void findByName_whenNotFound_shouldWrapInCountryProviderException() {
        ExchangeFunction exchangeFunction = request -> Mono.just(
                ClientResponse.create(HttpStatus.NOT_FOUND)
                        .build()
        );

        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:9999")
                .exchangeFunction(exchangeFunction)
                .build();

        CountryClientAdapter adapter = new CountryClientAdapter(webClient);

        StepVerifier.create(adapter.findByName("INVALID"))
                .expectErrorMatches(e -> e instanceof CountryProviderException
                        && e.getMessage().contains("País no encontrado"))
                .verify();
    }

    @Test
    void findByName_whenGenericError_shouldWrapInCountryProviderException() {
        ExchangeFunction exchangeFunction = request ->
                Mono.error(new RuntimeException("Connection refused"));

        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:9999")
                .exchangeFunction(exchangeFunction)
                .build();

        CountryClientAdapter adapter = new CountryClientAdapter(webClient);

        StepVerifier.create(adapter.findByName("Peru"))
                .expectError(CountryProviderException.class)
                .verify();
    }
}
