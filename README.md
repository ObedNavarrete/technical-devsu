# Banking Microservices System

A distributed banking system with two microservices: **mscliente** (client management) and **mscuenta** (accounts/movements). Uses RabbitMQ for asynchronous communication and Redis for caching.

## Quick Start

### Prerequisites
- Java 21+, Maven 3.8+, Docker, Docker Compose
- Ports 5432, 6379, 5672, 8081, 8082 available

### Setup & Run

```bash
# Build
cd mscliente && mvn clean package -DskipTests && cd ..
cd mscuenta && mvn clean package -DskipTests && cd ..

# Deploy
docker-compose up --build -d

# Verify
docker-compose ps
```

Services: http://localhost:8081 (mscliente), http://localhost:8082 (mscuenta)

## Technology Stack

- Java 21, Spring Boot 3.3, Maven 3.8+
- PostgreSQL 15, Redis 7, RabbitMQ 3.12
- Docker & Docker Compose
- JUnit 5, Mockito

## Architecture

```
mscliente/                          mscuenta/
├── entity/, dto/, service/         ├── entity/, dto/, service/
├── controller/, repository/        ├── controller/, repository/
├── config/, exception/             └── config/, exception/

Connected via RabbitMQ + Redis + PostgreSQL
```

### Key Patterns
- Repository Pattern (data access abstraction)
- CQRS (separated read/write operations)
- Asynchronous Messaging (RabbitMQ)
- Distributed Caching (Redis)

## Installation

### 1. Build
```bash
cd mscliente && mvn clean package -DskipTests && cd ..
cd mscuenta && mvn clean package -DskipTests && cd ..
```

### 2. Deploy with Docker
```bash
docker-compose up --build -d
```

### 3. Verify
```bash
docker-compose ps
```

### 4. Testing
- Please use the postman collection located in the `postman/` directory to test the API endpoints.

## API Endpoints

### Clients (http://localhost:8081)
```
GET    /clientes              - List all clients
GET    /clientes/{id}         - Get client
POST   /clientes              - Create client
PUT    /clientes/{id}         - Update client
DELETE /clientes/{id}         - Delete client
```

### Accounts (http://localhost:8082)
```
GET    /cuentas               - List all accounts
GET    /cuentas?accountNumber=X - Get account by number
POST   /cuentas               - Create account (number auto-generated)
PATCH  /cuentas               - Update account status
DELETE /cuentas               - Delete account
```

### Movements (http://localhost:8082)
```
GET    /movimientos           - List all movements
POST   /movimientos           - Record movement (deposit/withdrawal)
```

### Reports (http://localhost:8082)
```
GET    /reportes?clientId=X&startDate=...&endDate=... - Generate report
```

### Example: Create Account
```bash
curl -X POST http://localhost:8082/cuentas \
  -H "Content-Type: application/json" \
  -d '{"accountType":"SAVINGS", "balance":2000, "clientId":1}'
```

### Example: Record Withdrawal
```bash
curl -X POST http://localhost:8082/movimientos \
  -H "Content-Type: application/json" \
  -d '{"accountNumber":"478758", "amount":-575.00}'
```

## Testing

```bash
cd mscliente && mvn clean test
cd ../mscuenta && mvn clean test
```

## Database Schema

### Person Table (mscliente)
```sql
CREATE TABLE person (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    gender VARCHAR(10) NOT NULL,
    age INTEGER NOT NULL,
    identification VARCHAR(255) UNIQUE NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(20)
);
```

### Client Table (mscliente)
```sql
CREATE TABLE client (
    client_id BIGINT PRIMARY KEY REFERENCES person(id),
    password VARCHAR(255) NOT NULL,
    status BOOLEAN NOT NULL
);
```

### Account Table (mscuenta)
```sql
CREATE TABLE account (
    account_number VARCHAR(255) PRIMARY KEY,
    account_type VARCHAR(50) NOT NULL,
    balance NUMERIC(19,2) NOT NULL,
    status BOOLEAN NOT NULL,
    client_id BIGINT NOT NULL
);
```

### Movement Table (mscuenta)
```sql
CREATE TABLE movement (
    id BIGSERIAL PRIMARY KEY,
    date TIMESTAMP,
    movement_type VARCHAR(50) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    balance NUMERIC(19,2) NOT NULL,
    account_number VARCHAR(255) NOT NULL REFERENCES account(account_number)
);
```

## Configuration

**mscliente/application.properties:**
- Port: 8081
- Database: bankdb (PostgreSQL)
- Redis: Client caching
- RabbitMQ: Event publishing

**mscuenta/application.properties:**
- Port: 8082
- Database: bankdb (PostgreSQL)
- Redis: Data caching
- RabbitMQ: Event consuming

## Asynchronous Communication

The system implements event-driven communication:

1. **mscliente** publishes client lifecycle events to RabbitMQ
2. **mscuenta** consumes these events to maintain a local cache of client information
3. Benefits: Loose coupling, scalability, resilience

## Error Handling

### Custom Exceptions
- `ResourceNotFoundException` - Resource not found (404)
- `AccountNotFoundException` - Account not found (404)
- `InsufficientFoundsException` - Insufficient balance (409)
- `InvalidOperationException` - Invalid operation (400)

## Cleanup

```bash
docker-compose down        # Stop containers
docker-compose down -v     # Stop and remove volumes
```

