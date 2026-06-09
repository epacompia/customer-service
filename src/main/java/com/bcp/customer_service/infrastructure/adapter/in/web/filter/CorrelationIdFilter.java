package com.bcp.customer_service.infrastructure.adapter.in.web.filter;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Filtro de trazabilidad: propaga o genera un X-Correlation-Id en cada request.
 *
 * <p>Usa Reactor Context (no MDC thread-local) para mantener el correlationId
 * a lo largo de la cadena reactiva. MDC no es seguro en programación reactiva
 * porque los operadores pueden ejecutarse en threads diferentes.</p>
 */
@Component
public class CorrelationIdFilter implements WebFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String CONTEXT_KEY = "correlationId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        String headerId = request.getHeaders().getFirst(CORRELATION_ID_HEADER);
        String correlationId = (headerId != null && !headerId.isBlank())
                ? headerId
                : UUID.randomUUID().toString();

        response.getHeaders().add(CORRELATION_ID_HEADER, correlationId);

        return chain.filter(exchange)
                .contextWrite(ctx -> ctx.put(CONTEXT_KEY, correlationId));
    }
}



