# Insurance Claim Service v1

Servicio reactivo de gestión de reclamaciones de seguros construido con **Spring Boot WebFlux**, **R2DBC** y **H2 Database**.

## Descripción General

Este servicio gestiona el ciclo de vida completo de las reclamaciones de seguros:
- ✅ **Crear reclamaciones** - Validación contra el servicio de pólizas
- ✅ **Evaluar reclamaciones** - Determinar si se aprueban, rechazan o quedan pendientes
- ✅ **Manejo de errores** - Excepciones personalizadas y respuestas consistentes

**Stack Tecnológico:**
- Java 17
- Spring Boot 3.5.10
- WebFlux (Reactive)
- R2DBC (Reactive Database Connectivity)
- H2 Database (En memoria)
- JUnit 5 + Mockito

---

## Cómo Probar el Flujo

#### 1. Crear una Reclamación
```
bash
curl -X POST http://localhost:8081/api/v1/claims \
-H "Content-Type: application/json" \
-d '{
"policyNumber": "POL-001",
"description": "Daño en el vehículo",
"amountRequested": 500.00
}'
```
**Respuesta (201 Created):**
```
json
{
"id": 1,
"policyNumber": "POL-001",
"claimDate": "2024-01-15",
"description": "Daño en el vehículo",
"amountRequested": 500.00,
"status": "PENDING"
}
```
#### 2. Evaluar una Reclamación
```
bash
curl -X POST http://localhost:8081/api/v1/claims/1/evaluate \
-H "Content-Type: application/json"
```
**Respuesta (200 OK):**
```
json
{
"id": 1,
"status": "APPROVED",
"message": "Claim approved"
}
```
---

## Endpoints

### 1. Crear Reclamación
```

POST /api/v1/claims
Content-Type: application/json

Request:
{
"policyNumber": "POL-001",
"description": "Descripción del daño",
"amountRequested": 500.00
}

Response: 201 Created
{
"id": 1,
"policyNumber": "POL-001",
"claimDate": "2024-01-15",
"description": "Descripción del daño",
"amountRequested": 500.00,
"status": "PENDING"
}
```
**Validaciones:**
- `policyNumber`: No puede estar vacío
- `description`: No puede estar vacío
- `amountRequested`: Debe ser un número positivo
- La póliza debe existir y estar activa
- El monto debe ser menor o igual a la cobertura

---

### 2. Evaluar Reclamación
```

POST /api/v1/claims/{id}/evaluate
Content-Type: application/json

Response: 200 OK
{
"id": 1,
"status": "APPROVED",
"message": "Claim approved"
}
```
**Lógica de Evaluación:**
- **APPROVED**: Monto ≤ 30% de la cobertura
- **PENDING**: Monto entre 30% y 100% de la cobertura
- **REJECTED**: 
  - Póliza no activa, O
  - Monto > cobertura

---

## Códigos de Error y Respuestas

### 404 Not Found
```
json
{
"timestamp": "2024-01-15T14:30:45",
"status": 404,
"error": "Not Found",
"message": "Policy with number POL-999 not found",
"path": "/api/v1/claims"
}
```
**Cuándo ocurre:**
- Póliza no encontrada
- Reclamación no encontrada (en evaluación)

### 400 Bad Request
```
json
{
"timestamp": "2024-01-15T14:30:45",
"status": 400,
"error": "Bad Request",
"message": "Requested amount 1500.00 exceeds coverage amount 1000.00",
"path": "/api/v1/claims"
}
```
**Cuándo ocurre:**
- Póliza no activa
- Monto solicitado > cobertura de la póliza
- Validación de input fallida

### 500 Internal Server Error
```
json
{
"timestamp": "2024-01-15T14:30:45",
"status": 500,
"error": "Internal Server Error",
"message": "An unexpected error occurred",
"path": "/api/v1/claims"
}
```

