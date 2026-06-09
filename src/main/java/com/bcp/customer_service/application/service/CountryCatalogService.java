package com.bcp.customer_service.application.service;

import com.bcp.customer_service.domain.model.Country;
import com.bcp.customer_service.domain.port.in.GetCountryUseCase;
import com.bcp.customer_service.domain.port.out.CountryClientPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servicio de aplicación para catálogo de países.
 * HU-S1-06: Consultar catálogo de países desde proveedor externo con caché reactivo.
 *
 * <p><b>Por qué no @Cacheable:</b> Spring Cache no es compatible con tipos reactivos (Mono/Flux).
 * @Cacheable almacenaría el Mono (publisher) en lugar del valor resuelto, haciendo que el caché
 * nunca funcione correctamente. Se usa en su lugar caché reactivo manual con Mono.cache(Duration)
 * + ConcurrentHashMap, que sí garantiza que el valor resuelto se almacene y se reutilice.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CountryCatalogService implements GetCountryUseCase {

    private final CountryClientPort countryClient;

    @Value("${cache.countries.ttl-minutes:60}")
    private long cacheTtlMinutes;

    // Caché reactivo: guarda Mono<Country> ya materializado con .cache(Duration)
    private final Map<String, Mono<Country>> nameCache = new ConcurrentHashMap<>();
    private final Map<String, Mono<Country>> codeCache = new ConcurrentHashMap<>();

    @Override
    public Mono<Country> getCountryByName(String countryName) {
        String key = countryName.toLowerCase();
        log.info("Consultando país por nombre: {}", countryName);
        return nameCache.computeIfAbsent(key,
                        k -> countryClient.findByName(countryName)
                                .cache(Duration.ofMinutes(cacheTtlMinutes)))
                .onErrorResume(ex -> {
                    nameCache.remove(key);
                    return Mono.error(ex);
                });
    }

    @Override
    public Mono<Country> getCountryByCode(String code) {
        String key = code.toUpperCase();
        log.info("Consultando país por código: {}", code);
        return codeCache.computeIfAbsent(key,
                        k -> countryClient.findByCode(code)
                                .cache(Duration.ofMinutes(cacheTtlMinutes)))
                .onErrorResume(ex -> {
                    codeCache.remove(key);
                    return Mono.error(ex);
                });
    }
}

