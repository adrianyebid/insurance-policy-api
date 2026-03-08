# Insurance Policy API

## Project Description
Spring Boot backend module for simplified insurance policy (`polizas`) management. It supports policy listing/filtering, risk management, renewals, cancellations, and a mock CORE integration event endpoint.

The implementation follows a layered architecture:
- controller
- service
- repository
- entity
- dto
- mapper
- exception
- config

## Technologies Used
- Java 21
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 Database
- Lombok
- JUnit 5 + Mockito + Spring MockMvc

## How to Run
1. Ensure Java 21+ and Maven are installed.
2. From project root:

```bash
mvn clean spring-boot:run
```

Application default URL:
- `http://localhost:8080`

## Run Tests
From project root:

```bash
mvn test
```

Run a specific test class:

```bash
mvn -Dtest=PolicyServiceTest test
mvn -Dtest=PolicyControllerTest test
```

## H2 Console
Enabled for local development:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:insurance_db`
- User: `sa`
- Password: *(empty)*

## Security Header (Required)
All API requests must include:

```http
x-api-key: 123456
```

If missing or invalid, API returns:
- `401 Unauthorized`

## Implemented Endpoints
1. `GET /polizas`
- Optional filters:
- `tipo` (`INDIVIDUAL` | `COLECTIVA`)
- `estado` (`ACTIVA` | `CANCELADA` | `RENOVADA`)

2. `GET /polizas/{id}/riesgos`
- List risks for a policy
- Returns `404` if policy does not exist

3. `POST /polizas/{id}/renovar`
- Renews policy
- Applies IPC increment to monthly rent
- Recalculates premium (`monthlyRentValue * durationMonths`)
- Sets status to `RENOVADA`
- Logs CORE notification attempt

4. `POST /polizas/{id}/cancelar`
- Cancels policy
- Cancels all associated risks
- Logs CORE notification attempt

5. `POST /polizas/{id}/riesgos`
- Adds risk to a policy
- Only allowed for `COLECTIVA` policy type
- Returns `400` for non-collective policies

6. `POST /riesgos/{id}/cancelar`
- Cancels risk
- Logs CORE notification attempt

7. `POST /core-mock/evento`
- Logs incoming event payload as attempted CORE operation

## Request/Response Examples

### 1) List policies
```bash
curl -X GET "http://localhost:8080/polizas?tipo=COLECTIVA&estado=ACTIVA" \
  -H "x-api-key: 123456"
```

### 2) Get policy risks
```bash
curl -X GET "http://localhost:8080/polizas/2/riesgos" \
  -H "x-api-key: 123456"
```

### 3) Renew policy
```bash
curl -X POST "http://localhost:8080/polizas/2/renovar" \
  -H "x-api-key: 123456"
```

### 4) Cancel policy
```bash
curl -X POST "http://localhost:8080/polizas/2/cancelar" \
  -H "x-api-key: 123456"
```

### 5) Add risk to policy
```bash
curl -X POST "http://localhost:8080/polizas/2/riesgos" \
  -H "x-api-key: 123456" \
  -H "Content-Type: application/json" \
  -d '{
    "riskType": "ROBO",
    "insuredAsset": "Local Comercial B1",
    "tenantReference": "TEN-COL-201",
    "coverageAmount": 95000
  }'
```

### 6) Cancel risk
```bash
curl -X POST "http://localhost:8080/riesgos/1/cancelar" \
  -H "x-api-key: 123456"
```

### 7) CORE mock event
```bash
curl -X POST "http://localhost:8080/core-mock/evento" \
  -H "x-api-key: 123456" \
  -H "Content-Type: application/json" \
  -d '{
    "evento": "ACTUALIZACION",
    "polizaId": 555
  }'
```

## Implemented Business Rules
- `INDIVIDUAL` policy can only have one risk (enforced by allowing risk creation only for `COLECTIVA`).
- A `CANCELADA` policy cannot be renewed.
- Cancelling a policy cancels all related risks.
- Adding a risk validates policy type (`COLECTIVA` required).
- Premium formula: `monthlyRentValue * durationMonths`.
- Renewal applies IPC increase before premium recalculation.

## Sample Seed Data
Data is auto-loaded at startup:
- 1 active `INDIVIDUAL` policy with one risk
- 1 active `COLECTIVA` policy with multiple risks
- 1 cancelled `COLECTIVA` policy
