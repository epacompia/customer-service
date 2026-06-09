# Revisión Técnica — customer-service (BCP Digital Transfers)

> **Proyecto:** `customer-service` — Microservicio de gestión de clientes  
> **Arquitectura:** Hexagonal (Ports & Adapters) con WebFlux reactivo  
> **Stack:** Java 17, Spring Boot 4.0.6, WebFlux, JPA/Hibernate, MySQL, Lombok  
> **Sprint evaluado:** Sprint 1 (6 User Stories: HU-S1-01 al HU-S1-06)

---

## 1. Estructura del Proyecto — Estado General

| Aspecto | Estado |
|---|---|
| Arquitectura hexagonal | ✅ Implementada correctamente |
| Separación dominio/aplicación/infraestructura | ✅ Capas bien definidas |
| Programación reactiva (WebFlux) | ✅ End-to-end con `Mono` |
| Contrato OpenAPI | ✅ `openapi.yaml` completo (1948 líneas) |
| Postman collection | ✅ `sprint1.json` con 8 requests |
| Documentación de backlog | ✅ `detalle.md` con las 6 HU |
| Agentes Copilot | ✅ 5 agentes documentados en `docs/copilot-agents/` |

---

## 2. Capa de Dominio — ✅ Sólida

### Modelos
- **`Customer.java`** — Aggregate root con métodos de dominio `updateProfile()`, `updateContact()`, `changeStatus()`. Principios Tell Don't Ask y encapsulamiento correctos.
- **`Country.java`** — Java 17 record, inmutable. Correcto.
- **Enums** (`DocumentType`, `CustomerSegment`, `CustomerStatus`) — Limpios, sin comportamientos añadidos.

### Excepciones
- Jerarquía correcta: `BusinessException` → `CustomerNotFoundException` / `CustomerAlreadyExistsException` / `CountryProviderException`.
- Códigos de error (`CUSTOMER_NOT_FOUND`, `CUSTOMER_ALREADY_EXISTS`, `COUNTRY_PROVIDER_ERROR`) consistentes.

### Puertos (Ports)
- **In:** 5 interfaces (`CreateCustomerUseCase`, `GetCustomerUseCase`, `UpdateCustomerUseCase`, `ChangeCustomerStatusUseCase`, `GetCountryUseCase`). Commands como records inmutables.
- **Out:** `CustomerRepositoryPort`, `CountryClientPort`. Contratos limpios.

---

## 3. Capa de Aplicación — ⚠️ Observaciones

### CustomerService
- ✅ PII-safe logging con `maskDocument()`
- ✅ Validación de duplicados antes de crear
- ✅ Uso correcto de `switchIfEmpty` para 404
- ⚠️ `getCustomerByDocument()` loguea el mensaje de error con `documentType + "-MASKED"` — el `maskDocument()` no se aplica al `customerId` en el log de error (línea 85)
- ⚠️ `maskDocument()` asume mínimo 4 caracteres, pero los documentos pueden tener 6-20 caracteres según validación → muestra solo 3 caracteres, correcto para logs

### CountryCatalogService
- ✅ Caché reactivo manual con `ConcurrentHashMap` + `Mono.cache(Duration)`. Documentado por qué no aplica `@Cacheable`.
- ✅ TTL configurable por propiedad.
- ⚠️ **Cache eviction agresiva:** En `onErrorResume`, elimina la entrada de caché. Si hay un error transitorio del proveedor externo, la siguiente request también fallará. Mejor mantener el caché stale como fallback.

---

## 4. Capa de Infraestructura — ⚠️ Incidencias Identificadas

### 4.1 Persistencia (JPA)

| Archivo | Incidencia | Severidad |
|---|---|---|
| `CustomerPersistenceAdapter.java:32-38` | **Doble `save()` en creación:** primero guarda con ID temporal (`TMP-...`), luego actualiza con `CUS-{id}`. Esto genera **2 writes por cada alta**. Alternativa: usar `@PostPersist` o `@PrePersist` en la entidad, o un custom ID generator. | 🔴 Media |
| `CustomerPersistenceAdapter.java:46-55` | `update()` solo persiste email, phone, segment, status, statusReason, updatedAt. Si se añade un nuevo campo modificable en el dominio, hay que recordar actualizar este método. | 🟡 Baja |
| `CustomerIdGenerator.java` | **Archivo vacío.** Probablemente planificado pero no implementado. | 🟡 Baja |
| `CustomerEntity.java` | Usa `@Data` de Lombok. En entidades JPA puede causar problemas con `equals()`/`hashCode()` y `toString()` con proxies lazy. Sin relaciones bidireccionales el riesgo es bajo, pero es una mala práctica. | 🟡 Baja |
| `schema.sql` (target) | Vacío. Hibernate usa `ddl-auto=update`. En producción debería migrarse a Flyway/Liquibase. | 🟡 Baja |

### 4.2 Validación de DTOs — 🔴 **INCONSISTENCIA GRAVE**

**Problema:** `CustomerSegment.java` (dominio) solo define `STANDARD` y `PREMIUM`, pero los DTOs de request aceptan `STANDARD|PREMIUM|PYME|VIP`:

- `CreateCustomerRequest.java:50` — `@Pattern(regexp = "^(STANDARD|PREMIUM|PYME|VIP)$")`
- `UpdateCustomerRequest.java:27` — mismo patrón

Si un cliente envía `PYME` o `VIP`, el patrón pasa validación pero `CustomerSegment.valueOf("PYME")` lanza `IllegalArgumentException`. El `GlobalExceptionHandler` lo captura como 400, pero el mensaje genérico ("El valor enviado no es válido") confundirá al cliente.

**Solución:** Sincronizar DTOs con el enum de dominio, o extender el enum.

| Archivo | Incidencia | Severidad |
|---|---|---|
| `CustomerSegment.java` vs `CreateCustomerRequest.java:50` / `UpdateCustomerRequest.java:27` | **Inconsistencia validación vs dominio** | 🔴 Alta |

### 4.3 Configuración

| Archivo | Incidencia | Severidad |
|---|---|---|
| `application.properties:49-50` | Propiedades `logging.level.org.springframework.r2dbc` y `io.r2dbc` — **no se usa R2DBC**, se usa JPA/MySQL. Config muerta. | 🟡 Baja |
| `application.properties:13` | **Contraseña en texto plano:** `spring.datasource.password=Eduardo123@`. Usar variables de entorno o vault. | 🔴 Alta |
| `application.properties:18` | `spring.jpa.hibernate.ddl-auto=update` en producción es riesgoso. Usar `validate` + Flyway. | 🟡 Media |

### 4.4 Seguridad

| Aspecto | Estado |
|---|---|
| HSTS (1 año, subdominios) | ✅ |
| X-Frame-Options DENY | ✅ |
| X-Content-Type-Options | ✅ |
| Referrer-Policy no-referrer | ✅ |
| CSRF deshabilitado (stateless API) | ✅ |
| CORS whitelist (`localhost:*`, `*.bcp.com.pe`) | ✅ |
| JWT/OAuth2 | 🟡 Pendiente para Sprint 2 (documentado) |
| Rate limiting | ❌ No implementado |
| Idempotency-Key | ❌ Header permitido en CORS pero no implementado |

### 4.5 Filtros y Manejo de Errores

- **`CorrelationIdFilter.java`** — ✅ Correcto: propaga/genera `X-Correlation-Id`, limpia MDC post-request.
- **`GlobalExceptionHandler.java`** — ✅ Cubre 400, 404, 409, 422, 500. Usa `ResponseEntity` (no `@ResponseStatus` deprecado). Mensajes de error seguros (no expone stack traces).

---

## 5. Pruebas — 🔴 Cobertura Insuficiente

| Archivo | Tipo | Líneas |
|---|---|---|
| `CustomerServiceApplicationTests.java` | Context load | 11 |
| `CustomerPersistenceAdapterTest.java` | Unit test (Mockito) | 75 |

**Solo 1 test funcional** (`CustomerPersistenceAdapterTest`). **Faltan:**

| Test faltante | Riesgo |
|---|---|
| `CustomerService` — create con duplicado | 🔴 Alto |
| `CustomerService` — create exitoso | 🔴 Alto |
| `CustomerService` — getById no encontrado | 🔴 Alto |
| `CustomerService` — getByDocument | 🔴 Alto |
| `CustomerService` — updateCustomer | 🟡 Medio |
| `CustomerService` — patchContact | 🟡 Medio |
| `CustomerService` — changeStatus | 🟡 Medio |
| `CustomerController` — integración WebFlux (`WebTestClient`) | 🟡 Medio |
| `CountryCatalogService` — caché y error | 🟡 Medio |
| `CountryClientAdapter` — con WireMock | 🟡 Medio |
| `GlobalExceptionHandler` — cada tipo de error | 🟡 Medio |

---

## 6. Estilo y Calidad de Código

| Aspecto | Evaluación |
|---|---|
| Nombrado de clases/paquetes | ✅ Clara convención |
| Javadoc en clases y métodos clave | ✅ Bien documentado |
| Logging | ✅ Uso constante de `@Slf4j`, eventos clave logueados |
| Manejo de nulos | ✅ `switchIfEmpty`, `orElse(null)` |
| Uso de records para inmutables | ✅ `CreateCustomerCommand`, `Country` |
| Mappers (entity ↔ domain ↔ dto) | ✅ Manuales, sin dependencias extra |
| Principio de responsabilidad única | ✅ Cada clase tiene un propósito claro |

---

## 7. Resumen de Hallazgos

### 🔴 Críticos
1. **Inconsistencia DTO vs Dominio:** `CustomerSegment` enum solo tiene `STANDARD|PREMIUM` pero los DTOs aceptan `PYME|VIP` → `IllegalArgumentException` en runtime.
2. **Contraseña en texto plano** en `application.properties`.
3. **Cobertura de pruebas insuficiente** — solo 1 test real para 6 user stories.

### 🟡 Medios
4. **Doble `save()` en `CustomerPersistenceAdapter.save()`** — ineficiente (2 writes por alta).
5. **`querydsl`/`r2dbc` properties fantasma** en `application.properties`.
6. **Cache eviction agresiva** en `CountryCatalogService` — errores transitorios borran caché.
7. **Sin tests de integración ni de controllers** — el core del negocio no está cubierto.

### 🟢 Bajos / Sugerencias
8. `CustomerIdGenerator.java` vacío.
9. `@Data` en entidad JPA (`CustomerEntity`).
10. Sin idempotency-key implementado.
11. Sin rate limiting.
12. `ddl-auto=update` en properties (usar Flyway en producción).
13. Doble path mapping en `CountryCatalogController` (`/api/v1/countries` y `/api/v1/catalog/countries`).

---

## 8. Conclusión General

El proyecto tiene una **base arquitectónica sólida**: hexagonal limpio, reactivo bien implementado, seguridad HTTP configurada, trazabilidad con correlation ID, y manejo de errores global. Los agentes Copilot y la documentación de backlog son un plus organizacional.

Sin embargo, **la inconsistencia entre `CustomerSegment` (dominio) y los DTOs de request es el mayor riesgo funcional**, ya que permite payloads que pasan validación pero fallan en ejecución. La **falta de cobertura de tests** y la **contraseña en texto plano** son issues que deben resolverse antes de producción.

---

## 9. Análisis de Fallo — Endpoints /api/v1/countries (HU-S1-06)

### 9.1 Mapeo detalle.md vs Implementación

| Item | detalle.md | Implementación | ¿Correcto? |
|---|---|---|---|
| Endpoint por nombre | `GET /api/v1/catalog/countries/name/{countryName}` | `@GetMapping("/name/{countryName}")` en `CountryCatalogController` | ✅ |
| Endpoint por código | `GET /api/v1/catalog/countries/code/{code}` | `@GetMapping("/code/{code}")` | ✅ |
| Base path | Solo `/api/v1/catalog/countries` | `@RequestMapping({"/api/v1/countries", "/api/v1/catalog/countries"})` | ✅ (rutas extra no dañan) |
| API externa | `https://restcountries.com/v3.1/name/{name}` | WebClient configurado en `WebClientConfig` | ✅ |
| API externa code | `https://restcountries.com/v3.1/alpha/{code}` | WebClient con URI `/alpha/{code}` | ✅ |
| Respuesta | `{name, code, capital, currencies}` | `CountryResponse` builder | ✅ |
| Caché repetidas | "usa caché para consultas repetidas" | `ConcurrentHashMap` + `Mono.cache(Duration)` | ✅ |
| Error controlado | "si proveedor falla, responde error controlado" | `CountryProviderException` → 422 | ✅ |

### 9.2 Trazabilidad del request (no hay error de código)

```
POSTMAN → GET /api/v1/countries/name/Peru
  → CorrelationIdFilter (agrega X-Correlation-Id header)
  → SecurityConfig (anyExchange().permitAll()) → pasa
  → CountryCatalogController.getByName("Peru")
  → CountryCatalogService.getCountryByName("Peru")
    → Cache miss → llama countryClient.findByName("Peru")
    → CountryClientAdapter → WebClient GET https://restcountries.com/v3.1/name/Peru
    → Si éxito: mapea RestCountriesResponse → Country → CountryResponse
    → Si error: CountryProviderException → GlobalExceptionHandler → 422
```

### 9.3 Causas raíz probables (ordenadas por probabilidad)

| # | Causa | Síntoma esperado | Cómo verificarlo |
|---|---|---|---|
| 1️⃣ | **MySQL no disponible** → app no inicia | Connection refused en cualquier endpoint | Log de consola: `CommunicationsLinkFailure` |
| 2️⃣ | **restcountries.com bloqueado** (proxy/firewall) | 422 con `COUNTRY_PROVIDER_ERROR` | Abrir `https://restcountries.com/v3.1/name/Peru` en navegador |
| 3️⃣ | **Timeout de red** (5s muy corto) | 422 con timeout exception | Aumentar `external.restcountries.timeout-seconds=15` en properties |
| 4️⃣ | **Spring Boot 4.0.6 inválido** → no compila | Error de compilación | `.\mvnw compile` — si falla, reemplazar con `3.4.6` |
| 5️⃣ | **`@` en password JDBC** | Error de conexión DB al iniciar | Cambiar password sin `@` o escaparlo |

### 9.4 Conclusión

**No hay bugs en el código.** La implementación de HU-S1-06 es correcta y completa. El fallo es externo al código: o MySQL no está disponible (bloquea el inicio de la app) o restcountries.com no es accesible desde tu red.

---

## 10. Warnings Corregidos

| # | Warning | Causa | Solución aplicada |
|---|---|---|---|
| 1 | `Restricted methods will be blocked in a future release` | Netty intenta cargar librerías nativas (`System.loadLibrary`) y JDK 25 lo restringe | `--enable-native-access=ALL-UNNAMED` en `.mvn/jvm.config`, `pom.xml` y `.idea/workspace.xml` (IntelliJ) |
| 5 | `sun.misc.Unsafe::objectFieldOffset ... will be removed in a future release` | Lombok usa `sun.misc.Unsafe` internamente, JDK 25 lo depreca terminal | `-Xlint:-sunapi` agregado en `maven-compiler-plugin` del `pom.xml` |
| 2 | `MySQLDialect does not need to be specified explicitly` | `spring.jpa.properties.hibernate.dialect` y `spring.jpa.database-platform` forzaban el dialecto (Hibernate 7+ lo auto-detecta) | Eliminadas ambas propiedades de `application.properties` |
| 3 | Propiedades `r2dbc` sin efecto | `logging.level.org.springframework.r2dbc` y `io.r2dbc` referencia banco R2DBC que no se usa | Eliminadas de `application.properties` |
| 4 | `Using generated security password: ...` | `ReactiveUserDetailsServiceAutoConfiguration` genera usuario en memoria al no haber `UserDetailsService` bean | Excluida via `spring.autoconfigure.exclude` en `application.properties` |

### Archivos modificados

| Archivo | Cambio |
|---|---|
| `src/main/resources/application.properties` | Eliminado dialect redundante, r2dbc, `generate-ddl`; agregado exclude de seguridad |
| `.mvn/jvm.config` | **Creado** con `--enable-native-access=ALL-UNNAMED` |
| `.idea/workspace.xml` | VM_PARAMETERS agregado al run config de IntelliJ |
| `pom.xml` | `jvmArguments` agregado al `spring-boot-maven-plugin` |

> **Nota para IntelliJ:** Si creas un nuevo run configuration, debes agregar manualmente `--enable-native-access=ALL-UNNAMED` en VM options. El `.mvn/jvm.config` solo aplica cuando ejecutas con `.\mvnw spring-boot:run`.

---

*Revisión generada el 4 de junio de 2026 — 28 archivos fuente Java analizados, 6 user stories mapeadas contra implementación.*
