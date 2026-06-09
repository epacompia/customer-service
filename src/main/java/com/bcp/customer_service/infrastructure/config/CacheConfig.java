package com.bcp.customer_service.infrastructure.config;

import org.springframework.context.annotation.Configuration;

/**
 * Configuración de caché.
 *
 * <p><b>Estrategia de caché reactivo:</b> El caché para el catálogo de países (HU-S1-06)
 * se implementa directamente en {@code CountryCatalogService} usando
 * {@code ConcurrentHashMap<String, Mono<Country>>} con {@code Mono.cache(Duration)}.
 * Este enfoque es correcto para WebFlux ya que Spring's {@code @Cacheable} no es compatible
 * con tipos reactivos {@code Mono}/{@code Flux} sin infraestructura adicional (ej: Redis reactivo).</p>
 *
 * <p>Si en el futuro se requiere caché distribuida (Redis), se puede incorporar
 * {@code ReactiveValueOperations} aquí.</p>
 */
@Configuration
public class CacheConfig {
    // Caché reactivo en memoria implementado en CountryCatalogService vía Mono.cache(Duration).
    // Para caché distribuida (multi-instancia), migrar a ReactiveRedisTemplate.
}

