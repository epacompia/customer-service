package com.bcp.customer_service.infrastructure.adapter.in.web.filter;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    void shouldUseExistingCorrelationId() {
        var request = MockServerHttpRequest.get("/api/v1/customers")
                .header("X-Correlation-Id", "existing-id-123")
                .build();
        var exchange = MockServerWebExchange.from(request);
        var chain = (WebFilterChain) mockExchange -> Mono.empty();

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        String responseCid = exchange.getResponse().getHeaders().getFirst("X-Correlation-Id");
        assertThat(responseCid).isEqualTo("existing-id-123");
    }

    @Test
    void shouldGenerateCorrelationIdWhenMissing() {
        var request = MockServerHttpRequest.get("/api/v1/customers").build();
        var exchange = MockServerWebExchange.from(request);
        var chain = (WebFilterChain) mockExchange -> Mono.empty();

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        String responseCid = exchange.getResponse().getHeaders().getFirst("X-Correlation-Id");
        assertThat(responseCid).isNotNull().isNotEmpty();
        assertThat(UUID.fromString(responseCid)).isNotNull();
    }
}
