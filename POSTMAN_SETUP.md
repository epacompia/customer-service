# Configuración de Postman - BCP Customer Service Sprint 1

## Paso 0: Asegúrate de que el proyecto está corriendo

```powershell
Set-Location 'D:\SPRINT 1\customer-service'
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot'
$env:Path="$env:JAVA_HOME\bin;" + $env:Path
.\mvnw.cmd spring-boot:run
```

Espera a ver este mensaje:
```
Netty started on port 8080
```

**En ese momento, las tablas ya se crearon automáticamente en `customer_db`.**

---

## Paso 1: Importar colección en Postman

### Opción A: Importar archivo (RECOMENDADO)

1. **Abre Postman**
2. **Click en "Import"** (esquina superior izquierda)
3. **Selecciona la pestaña "Upload Files"**
4. **Busca y selecciona**: `D:\SPRINT 1\customer-service\sprint1.json`
5. **Click "Import"**

### Opción B: Importar desde URL

1. **Click en "Import"**
2. **Selecciona "Paste Raw Text"**
3. **Copia todo el contenido de `sprint1.json`**
4. **Pega en Postman y click "Continue"**

---

## Paso 2: Usa los endpoints

### Crear cliente (POST)

- **Endpoint**: `POST http://localhost:8080/api/v1/customers`
- **Body:**
```json
{
  "documentType": "DNI",
  "documentNumber": "12345678",
  "firstName": "Juan",
  "lastName": "Pérez",
  "email": "juan.perez@example.com",
  "phone": "+51987654321",
  "residenceCountry": "PE",
  "segment": "PREMIUM"
}
```

**Response** (ejemplo):
```json
{
  "customerId": "CUS-000001",
  "documentType": "DNI",
  "documentNumber": "12345678",
  "firstName": "Juan",
  "lastName": "Pérez",
  "email": "juan.perez@example.com",
  "phone": "+51987654321",
  "residenceCountry": "PE",
  "segment": "PREMIUM",
  "status": "ACTIVE",
  "createdAt": "2026-06-03T13:15:00Z",
  "updatedAt": null
}
```

### Obtener cliente (GET)

- **Endpoint**: `GET http://localhost:8080/api/v1/customers/CUS-000001`
- **Sin body**

### Actualizar cliente (PUT)

- **Endpoint**: `PUT http://localhost:8080/api/v1/customers/CUS-000001`
- **Body:**
```json
{
  "email": "juan.nuevo@example.com",
  "phone": "+51912345678",
  "segment": "GOLD"
}
```

### Cambiar estado (PATCH)

- **Endpoint**: `PATCH http://localhost:8080/api/v1/customers/CUS-000001/status`
- **Body:**
```json
{
  "status": "INACTIVE",
  "reason": "Cliente solicita suspensión"
}
```

### Actualizar contacto (PATCH)

- **Endpoint**: `PATCH http://localhost:8080/api/v1/customers/CUS-000001/contact`
- **Body:**
```json
{
  "email": "juan.contacto@example.com",
  "phone": "+51999999999"
}
```

---

## Paso 3: Ver Swagger UI

Abre en el navegador:
```
http://localhost:8080/swagger-ui.html
```

Verás toda la API documentada automáticamente.

---

## Paso 4: Dónde se crean las tablas

**NO hay que hacer nada manual.**

Cuando el proyecto arranca (`spring-boot:run`):

1. ✅ Lee `CustomerEntity.java` (anotada con `@Entity`)
2. ✅ Hibernate se conecta a `customer_db` (credenciales en `application.properties`)
3. ✅ Genera la tabla `customers` automáticamente
4. ✅ Los endpoints están listos

**Tabla creada:** `customers`

**Campos:**
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `customer_id` (VARCHAR 20, UNIQUE) → ej: CUS-000001
- `document_type` (VARCHAR 20)
- `document_number` (VARCHAR 30)
- `first_name` (VARCHAR 100)
- `last_name` (VARCHAR 100)
- `email` (VARCHAR 150)
- `phone` (VARCHAR 20)
- `residence_country` (VARCHAR 5)
- `segment` (VARCHAR 20)
- `status` (VARCHAR 20, DEFAULT 'ACTIVE')
- `status_reason` (VARCHAR 255)
- `created_at` (TIMESTAMP)
- `updated_at` (TIMESTAMP)

---

## Archivos que YA NO necesitas

❌ `src/main/resources/schema.sql` → **Puedes eliminarlo, Hibernate lo reemplaza**

## Archivos que usamos

✅ `application.properties` → Configuración de R2DBC + Hibernate
✅ `pom.xml` → Dependencias WebFlux + R2DBC + JPA
✅ `CustomerEntity.java` → Anotaciones JPA + R2DBC
✅ `sprint1.json` → Colección Postman

---

## Flujo de datos (WebFlux Reactivo)

```
Postman
  ↓
REST Controller (WebFlux) → Mono<>
  ↓
Service (WebFlux) → Mono<>
  ↓
Repository (R2DBC) → Mono<>
  ↓
MySQL (customer_db) ← Tablas creadas por Hibernate
```

**100% reactivo con Java 17.**

