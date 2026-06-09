DOCUMENTO DE EJECUCIÓN
BCP Digital Transfers Platform
Backlog detallado por sprint para desarrollo
1. Reglas globales vigentes
   Monedas soportadas
   PEN
   USD
   Límite de transferencias
   mínimo: 1.00 PEN
   máximo: 500.00 PEN
   Regla de validación en USD
   Si una transferencia viene en USD, debe convertirse a PEN para validar que el equivalente esté entre 1.00 y 500.00 PEN.

Estados de transferencia
PENDING
COMPLETED
FAILED
SCHEDULED
ON_HOLD
CANCELLED
REJECTED
2. SPRINT 1
   Objetivo del sprint
   Construir las bases del dominio:

clientes
cuentas
catálogo de países
Este sprint debe dejar lista la capacidad de:

registrar cliente
consultarlo
actualizarlo
crear cuenta
consultar cuentas
HU-S1-01 — Registrar cliente
Microservicio owner
customer-service

Objetivo
Como sistema bancario, quiero registrar un cliente para poder asociarle cuentas y permitir futuras operaciones.

Endpoints a crear
Text
POST /api/v1/customers
Contrato request
JSON
{
"documentType": "DNI",
"documentNumber": "12345678",
"firstName": "Juan",
"lastName": "Perez",
"email": "juan.perez@example.com",
"phone": "999888777",
"residenceCountry": "PE",
"segment": "STANDARD"
}
Contrato response
JSON
{
"customerId": "CUS-000001",
"documentType": "DNI",
"documentNumber": "12345678",
"firstName": "Juan",
"lastName": "Perez",
"email": "juan.perez@example.com",
"phone": "999888777",
"residenceCountry": "PE",
"segment": "STANDARD",
"status": "ACTIVE",
"createdAt": "2026-06-02T10:00:00Z"
}
Reglas de negocio
no puede existir otro cliente con mismo documentType + documentNumber
segment solo puede ser STANDARD o PREMIUM
residenceCountry debe ser ISO alpha-2
email debe tener formato válido
estado inicial del cliente es ACTIVE
Criterios de aceptación
dado un request válido, crea cliente y responde 201 Created
si el documento ya existe, responde 409 Conflict
si faltan campos obligatorios, responde 400 Bad Request
si email es inválido, responde error de validación
debe persistir correctamente la información
debe generar un customerId único
Qué debes construir
entidad Customer
DTO request/response
repository
service
controller
validaciones Bean Validation
unique index por documento
manejo de errores
Dependencias
ninguna


HU-S1-02 — Consultar cliente por ID
Microservicio owner
customer-service

Objetivo
Como sistema, quiero consultar un cliente por su identificador para recuperar su información.

Endpoints a crear
Text
GET /api/v1/customers/{customerId}
Contrato response
JSON
{
"customerId": "CUS-000001",
"documentType": "DNI",
"documentNumber": "12345678",
"firstName": "Juan",
"lastName": "Perez",
"email": "juan.perez@example.com",
"phone": "999888777",
"residenceCountry": "PE",
"segment": "STANDARD",
"status": "ACTIVE",
"createdAt": "2026-06-02T10:00:00Z",
"updatedAt": "2026-06-02T10:00:00Z"
}
Criterios de aceptación
si el cliente existe, responde 200 OK
si no existe, responde 404 Not Found
debe devolver todos los datos principales del cliente
Qué debes construir
consulta por customerId
mapper entity → response
error CUSTOMER_NOT_FOUND
Dependencias
HU-S1-01
HU-S1-03 — Consultar cliente por documento
Microservicio owner
customer-service

Objetivo
Como sistema, quiero consultar un cliente por documento para facilitar búsquedas operativas.

Endpoints a crear
Text
GET /api/v1/customers/document/{documentType}/{documentNumber}
Contrato response
Igual al de consulta por ID.

Criterios de aceptación
si existe, responde 200
si no existe, responde 404
la consulta debe ser exacta por documento
Qué debes construir
query repository por documento
controller y service asociados
Dependencias
HU-S1-01
HU-S1-04 — Actualizar datos de cliente
Microservicio owner
customer-service

Objetivo
Como sistema, quiero actualizar datos editables del cliente para mantener su información vigente.

Endpoints a crear
Text
PUT /api/v1/customers/{customerId}
PATCH /api/v1/customers/{customerId}/contact
Contrato request PUT
JSON
{
"email": "nuevo.email@example.com",
"phone": "988777666",
"segment": "PREMIUM"
}
Contrato request PATCH
JSON
{
"email": "nuevo.email@example.com",
"phone": "988777666"
}
Contrato response
Response completo del cliente actualizado.

Reglas de negocio
no se puede cambiar documento
email debe seguir siendo válido
segment solo puede ser STANDARD o PREMIUM
Criterios de aceptación
actualiza solo campos permitidos
no cambia documento
si cliente no existe, responde 404
actualiza updatedAt
Qué debes construir
DTOs de update
service de actualización
validación de campos modificables
Dependencias
HU-S1-01


HU-S1-05 — Cambiar estado de cliente
Microservicio owner
customer-service

Objetivo
Como sistema, quiero cambiar el estado del cliente para controlar su operatividad.

Endpoints a crear
Text
PATCH /api/v1/customers/{customerId}/status
Contrato request
JSON
{
"status": "BLOCKED",
"reason": "KYC_PENDING"
}
Contrato response
JSON
{
"customerId": "CUS-000001",
"status": "BLOCKED",
"updatedAt": "2026-06-02T12:00:00Z"
}
Reglas de negocio
estados válidos: ACTIVE, INACTIVE, BLOCKED
debe registrarse motivo del cambio
Criterios de aceptación
cambia estado si cliente existe
responde 404 si no existe
persiste motivo
actualiza updatedAt
Qué debes construir
endpoint de status
value object o enum para estados
auditoría simple o registro de motivo
Dependencias
HU-S1-01
HU-S1-06 — Consultar catálogo de países
Microservicio owner
customer-service

Objetivo
Como sistema, quiero consultar países desde un proveedor externo para validar residencia del cliente.

Endpoints a crear
Text
GET /api/v1/catalog/countries/name/{countryName}
GET /api/v1/catalog/countries/code/{code}
APIs externas
Text
GET https://restcountries.com/v3.1/name/{countryName}
GET https://restcountries.com/v3.1/alpha/{code}
Contrato response interno
JSON
{
"name": "Peru",
"code": "PE",
"capital": "Lima",
"currencies": ["PEN"]
}
Criterios de aceptación
permite búsqueda por nombre
permite búsqueda por código
devuelve respuesta normalizada
si proveedor falla, responde error controlado
usa caché para consultas repetidas
Qué debes construir
cliente HTTP externo
mapper del proveedor a modelo interno
política de caché
timeout / manejo de error
Dependencias
ninguna
