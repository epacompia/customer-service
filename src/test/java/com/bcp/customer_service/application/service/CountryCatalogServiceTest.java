package com.bcp.customer_service.application.service;

import com.bcp.customer_service.domain.exception.CountryProviderException;
import com.bcp.customer_service.domain.model.Country;
import com.bcp.customer_service.domain.port.out.CountryClientPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CountryCatalogServiceTest {

    @Mock
    private CountryClientPort countryClient;

    @InjectMocks
    private CountryCatalogService service;

    private final Country peru = new Country("Peru", "PE", "Lima", List.of("PEN"));

    @Test
    void getCountryByName_whenFound_shouldReturnCountry() {
        ReflectionTestUtils.setField(service, "cacheTtlMinutes", 60L);
        when(countryClient.findByName("Peru")).thenReturn(Mono.just(peru));

        StepVerifier.create(service.getCountryByName("Peru"))
                .assertNext(c -> {
                    assertThat(c.name()).isEqualTo("Peru");
                    assertThat(c.code()).isEqualTo("PE");
                })
                .verifyComplete();
    }

    @Test
    void getCountryByName_whenProviderFails_shouldReturnError() {
        ReflectionTestUtils.setField(service, "cacheTtlMinutes", 60L);
        when(countryClient.findByName("INVALID"))
                .thenReturn(Mono.error(new CountryProviderException("Not found")));

        StepVerifier.create(service.getCountryByName("INVALID"))
                .expectError(CountryProviderException.class)
                .verify();
    }

    @Test
    void getCountryByCode_whenFound_shouldReturnCountry() {
        ReflectionTestUtils.setField(service, "cacheTtlMinutes", 60L);
        when(countryClient.findByCode("PE")).thenReturn(Mono.just(peru));

        StepVerifier.create(service.getCountryByCode("PE"))
                .assertNext(c -> assertThat(c.code()).isEqualTo("PE"))
                .verifyComplete();
    }

    @Test
    void getCountryByCode_whenProviderFails_shouldReturnError() {
        ReflectionTestUtils.setField(service, "cacheTtlMinutes", 60L);
        when(countryClient.findByCode("XX"))
                .thenReturn(Mono.error(new CountryProviderException("Not found")));

        StepVerifier.create(service.getCountryByCode("XX"))
                .expectError(CountryProviderException.class)
                .verify();
    }
}
