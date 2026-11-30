# SmartCart Cart Service

Base del microservicio de carritos de SmartCart. El estado actual incluye los modelos `Cart` y `CartItem`, el repositorio `CartRepository` basado en Spring Data Redis y el endpoint de salud de Spring Boot Actuator. La API de carrito descrita en la documentación todavía está planificada y no está implementada.

## Tech Stack

- Java 21
- Spring Boot
- Spring Data Redis
- Redis
- Maven

## Local Development

### Requirements

- Java 21
- Docker
- Maven (se incluye Maven Wrapper para ejecutar los comandos sin una instalación global)

### Redis

Start Redis:

```bash
docker run -d --name smartcart-redis -p 6379:6379 redis:7-alpine
```

Verify connectivity:

```bash
docker exec smartcart-redis redis-cli ping
```

Expected response:

```text
PONG
```

### Run the application

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Application URL: http://localhost:8081

Health check: http://localhost:8081/actuator/health

## Documentation

- [Cart domain](docs/cart-domain.md)
- [Redis persistence](docs/redis-persistence.md)
- [Planned API](docs/api.md)
- [Architecture overview](docs/architecture/architecture.md)
- [System context](docs/architecture/system-context.md)
- [Project roadmap](docs/project-roadmap.md)

## API Testing

The Postman collection is available at:

`postman/SmartCart-Cart-Service.postman_collection.json`

Import this file into Postman to execute the Cart Service API requests.