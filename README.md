# Sistema de Gestión de Cuentas Bancarias

Aplicación bancaria reactiva implementada con Clean Architecture para la gestión de cuentas y transacciones utilizando Spring WebFlux y programación reactiva.

## Stack Tecnológico

- Java 17+
- Spring Boot 3
- Spring WebFlux 
- Project Reactor
- Spring Data R2DBC con H2

## Arquitectura

El proyecto sigue los principios de Clean Architecture

## Modelo de Dominio

### Account

Reglas de negocio:
- El saldo inicial siempre es 0
- El número de cuenta debe ser único
- No se permite saldo negativo

### Transaction

Reglas de negocio:
- El monto debe ser mayor a 0
- Se valida saldo suficiente para retiros
- Se registra el saldo antes y después de cada operación

## API REST

### Endpoints de Cuentas

```
POST   /api/v1/accounts
GET    /api/v1/accounts
GET    /api/v1/accounts/{accountNumber}/balance
```

### Endpoints de Transacciones

```
POST   /api/v1/accounts/{accountNumber}/deposit
POST   /api/v1/accounts/{accountNumber}/withdraw
GET    /api/v1/accounts/{accountNumber}/transactions
```

### Códigos de Respuesta

- 200 OK - Operación exitosa
- 201 Created - Recurso creado
- 400 Bad Request - Validación fallida o saldo insuficiente
- 404 Not Found - Cuenta no encontrada
- 409 Conflict - Cuenta duplicada
- 500 Internal Server Error - Error del servidor

## Ejecución

### Compilar el proyecto

```bash
./gradlew build
```

### Ejecutar tests

```bash
./gradlew test
```

### Ejecutar la aplicación

```bash
./gradlew bootRun
```

## Documentación de la API

La documentación interactiva de la API está disponible mediante Swagger UI

## Pruebas

### Crear una cuenta

```bash
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "1234567890",
    "holder": "Juan Pérez"
  }'
```

### Consultar saldo

```bash
curl -X GET http://localhost:8080/api/v1/accounts/1234567890/balance
```

### Realizar depósito

```bash
curl -X POST http://localhost:8080/api/v1/accounts/1234567890/deposit \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 500.00
  }'
```

### Realizar retiro

```bash
curl -X POST http://localhost:8080/api/v1/accounts/1234567890/withdraw \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 200.00
  }'
```

### Consultar historial de transacciones

```bash
curl -X GET http://localhost:8080/api/v1/accounts/1234567890/transactions
```

### Listar todas las cuentas

```bash
curl -X GET http://localhost:8080/api/v1/accounts
```

## Testing

El proyecto incluye pruebas unitarias y de integración con una cobertura superior al 80%.

### Ejecutar todas las pruebas

```bash
./gradlew test
```

## Notas

- Los endpoints utilizan el número de cuenta como identificador de negocio
- Todas las transacciones quedan registradas con el saldo anterior y nuevo
- Las validaciones incluyen saldo suficiente para retiros y montos positivos
