package com.bcp.customer_service.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.header.ReferrerPolicyServerHttpHeadersWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

/**
 * Configuración de Spring Security reactivo (WebFlux).
 *
 * <p><b>Sprint 1 — Desarrollo:</b> todos los endpoints de negocio son accesibles sin token.
 * En Sprint 2 se debe implementar JWT Bearer / OAuth2 Resource Server.</p>
 *
 * <p>Ya implementado desde Sprint 1:</p>
 * <ul>
 *   <li>Headers HTTP de seguridad (HSTS, X-Frame-Options, X-Content-Type-Options, etc.)</li>
 *   <li>CSRF deshabilitado (correcto para APIs REST stateless)</li>
 *   <li>CORS con lista blanca explícita</li>
 *   <li>H2 Console solo accesible en perfil local</li>
 * </ul>
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_PATHS = {
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/webjars/**",
            "/actuator/health"
    };

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                // ─── CSRF: deshabilitado — API REST stateless, sin cookies de sesión ──
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                // ─── Headers de seguridad HTTP ────────────────────────────────────────
                .headers(headers -> headers
                        // Previene clickjacking
                        .frameOptions(frameOptions -> frameOptions.mode(
                                org.springframework.security.web.server.header.XFrameOptionsServerHttpHeadersWriter.Mode.DENY))
                        // Previene MIME sniffing
                        .contentTypeOptions(org.springframework.security.config.Customizer.withDefaults())
                        // HSTS: fuerza HTTPS por 1 año
                        .hsts(hsts -> hsts
                                .includeSubdomains(true)
                                .maxAge(Duration.ofDays(365)))
                        // Política de referrer
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicyServerHttpHeadersWriter.ReferrerPolicy.NO_REFERRER))
                        // Sin caché para respuestas sensibles
                        .cache(org.springframework.security.config.Customizer.withDefaults())
                )

                // ─── CORS: lista blanca explícita ────────────────────────────────────
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // ─── Autorización ────────────────────────────────────────────────────
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(PUBLIC_PATHS).permitAll()
                        // H2 Console: solo para desarrollo local
                        .pathMatchers("/h2-console/**").permitAll()
                        // Sprint 1: todos los endpoints de negocio abiertos
                        // TODO Sprint 2: reemplazar por .authenticated() + JWT/OAuth2
                        .anyExchange().permitAll()
                )

                // ─── Deshabilitar métodos de autenticación clásica ───────────────────
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .build();
    }

    /**
     * ReactiveUserDetailsService vacío — evita que Spring Security genere
     * un password aleatorio ("Using generated security password: ...").
     * No usamos autenticación por usuario en este microservicio.
     */
    @Bean
    public ReactiveUserDetailsService noopUserDetailsService() {
        return username -> Mono.empty();
    }

    /**
     * CORS: lista blanca de orígenes permitidos.
     * En producción, restringir a dominios específicos del frontend BCP.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // TODO Sprint 2 — Producción: reemplazar por lista de dominios BCP reales
        config.setAllowedOriginPatterns(List.of("http://localhost:*", "https://*.bcp.com.pe"));
        config.setAllowedMethods(List.of(
                HttpMethod.GET.name(),
                HttpMethod.POST.name(),
                HttpMethod.PUT.name(),
                HttpMethod.PATCH.name(),
                HttpMethod.DELETE.name(),
                HttpMethod.OPTIONS.name()
        ));
        config.setAllowedHeaders(List.of(
                "Authorization", "Content-Type", "Accept",
                "X-Correlation-Id", "Idempotency-Key"
        ));
        config.setExposedHeaders(List.of("X-Correlation-Id"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}

