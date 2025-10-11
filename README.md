# Franchise Management API

A reactive REST API for managing franchise networks built with Spring WebFlux and Clean Architecture principles.

## Overview

This API provides comprehensive management capabilities for franchise networks, including franchise creation, branch operations, and product inventory management. The application follows Hexagonal Architecture principles with clear separation of concerns.

## Technology Stack

- **Java 17** - Programming language
- **Spring Boot 3.3.6** - Application framework
- **Spring WebFlux** - Reactive web framework
- **MongoDB** - NoSQL database for reactive operations
- **Gradle** - Build tool (Groovy DSL)
- **Docker** - Containerization platform
- **OpenAPI 3** - API documentation
- **Lombok** - Code generation
- **MapStruct** - Object mapping
- **Bean Validation** - Request validation
- **Spring Boot Actuator** - Health checks and monitoring
- **Resilience4j** - Circuit breaker, retry, and bulkhead patterns
- **Micrometer** - Metrics and tracing
- **JUnit 5** - Testing framework
- **Mockito** - Mocking framework
- **Reactor Test** - Reactive testing support

## Architecture

The application follows **Clean Architecture** principles with clear separation of concerns and dependency inversion:

```
├── Domain Layer (Core Business Logic)
│   ├── model/ (Franchise, Branch, Product, TopStockProduct)
│   ├── api/ (Service Ports - Interfaces)
│   ├── spi/ (Persistence Ports - Interfaces)
│   ├── usecase/ (Use Cases - Business Logic)
│   ├── exceptions/ (BusinessException, TechnicalException)
│   ├── enums/ (TechnicalMessage)
│   └── constants/ (Constants)
├── Application Layer (Configuration)
│   └── config/ (UseCasesConfig - Dependency Injection)
└── Infrastructure Layer (External Concerns)
    ├── adapters/
    │   └── persistenceadapter/ (MongoDB Adapters, Entities, Mappers, Repositories)
    └── entrypoints/
        ├── dto/ (Request/Response DTOs)
        ├── handler/ (REST Handlers)
        ├── mapper/ (MapStruct Mappers)
        └── RouterRest.java (Route Configuration)
```

### Clean Architecture Principles

- **Dependency Inversion**: Domain layer doesn't depend on infrastructure
- **Separation of Concerns**: Clear boundaries between layers
- **Testability**: Easy to unit test with mocks
- **Maintainability**: Changes in one layer don't affect others
- **Scalability**: Easy to add new adapters or entry points

### Key Features

- **Reactive Programming**: Full reactive stack using Spring WebFlux and Project Reactor
- **Clean Architecture**: Clear separation between domain, application, and infrastructure layers
- **Dependency Inversion**: Domain layer independent of external frameworks
- **MongoDB Integration**: Reactive MongoDB with automatic index creation and validation
- **Resilience Patterns**: Circuit breaker, retry, and bulkhead with Resilience4j
- **Observability**: Metrics and tracing with Micrometer and Brave
- **API Documentation**: Complete OpenAPI 3 documentation with Swagger UI
- **Health Monitoring**: Comprehensive health checks and application metrics
- **Testing**: Comprehensive test suite with JUnit 5, Mockito, and Reactor Test
- **Containerization**: Docker support for easy deployment and scaling

## Getting Started

### Prerequisites

- Java 17 or higher
- Gradle 7.0+
- Docker/Podman and Docker Compose/Podman Compose (for containerized deployment)
- MongoDB Atlas account (cloud database)

### Local Development Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd franchise-api
   ```

2. **Build the application**
   ```bash
   ./gradlew build
   ```

3. **Run the application**
   ```bash
   ./gradlew bootRun
   ```

4. **Access the services**
   - API Base URL: http://localhost:8080/api/v1
   - Swagger UI: http://localhost:8080/swagger-ui.html and openapi.yaml
   - Health Check: http://localhost:8080/actuator/health
   - Metrics: http://localhost:8080/actuator/prometheus

### Container Deployment (Docker/Podman)

1. **Build the application**
   ```bash
   ./gradlew clean build
   ```

2. **Start the container**
   ```bash
   # With Docker
   docker-compose up -d
   
   # With Podman
   podman-compose up -d
   ```

3. **View application logs**
   ```bash
   # With Docker
   docker logs -f franchise-api
   
   # With Podman
   podman logs -f franchise-api
   ```

4. **Stop the container**
   ```bash
   # With Docker
   docker-compose down
   
   # With Podman
   podman-compose down
   ```

## Current Implementation Status

### ✅ Completed Features

- **HU001**: Configigure Base Technical (Dependencies)
- **HU002**: Franchise Management (Create, Update Name)
- **HU003**: Branch Management (Add to Franchise, Update Name)
- **HU004**: Product Management (Add, Remove, Update Stock, Update Name)
- **HU005**: Top Stock Products by Franchise
- **HU006**: Dockerization (Container Support)

### Technical Features

- **Clean Architecture**: Domain-driven design with dependency inversion
- **Reactive Architecture**: Spring WebFlux with Project Reactor
- **Database Integration**: MongoDB Atlas with reactive drivers
- **Resilience Patterns**: Circuit breaker, retry, and bulkhead with Resilience4j
- **Observability**: Metrics and distributed tracing with Micrometer and Brave
- **API Documentation**: Complete OpenAPI 3 with Swagger UI
- **Health Monitoring**: Spring Boot Actuator with comprehensive metrics
- **Testing Framework**: JUnit 5, Mockito, and Reactor Test with 100% test coverage
- **Object Mapping**: MapStruct for efficient DTO mapping
- **Containerization**: Docker/Podman Compose for easy deployment

### Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/nequi/franchise/
│   │       ├── FranchiseServiceApplication.java
│   │       ├── domain/
│   │       │   ├── model/ (Franchise, Branch, Product, TopStockProduct)
│   │       │   ├── api/ (Service Ports - FranchiseServicePort, BranchServicePort, ProductServicePort)
│   │       │   ├── spi/ (Persistence Ports - FranchisePersistencePort, BranchPersistencePort, ProductPersistencePort)
│   │       │   ├── usecase/ (Use Cases - FranchiseUseCase, BranchUseCase, ProductUseCase)
│   │       │   ├── exceptions/ (BusinessException, TechnicalException)
│   │       │   ├── enums/ (TechnicalMessage)
│   │       │   └── constants/ (Constants)
│   │       ├── application/
│   │       │   └── config/ (UseCasesConfig - Dependency Injection)
│   │       └── infrastructure/
│   │           ├── adapters/
│   │           │   └── persistenceadapter/ (MongoDB Adapters, Entities, Mappers, Repositories)
│   │           └── entrypoints/
│   │               ├── dto/ (Request/Response DTOs)
│   │               ├── handler/ (REST Handlers)
│   │               ├── mapper/ (MapStruct Mappers)
│   │               └── RouterRest.java (Route Configuration)
│   └── resources/
│       └── application.yml
├── test/
│   ├── java/
│   │   └── com/nequi/franchise/
│   │       ├── domain/usecase/ (Unit Tests for Use Cases)
│   │       ├── infrastructure/adapters/persistenceadapter/ (Unit Tests for Adapters)
│   │       └── integration/ (Integration Tests)
│   └── resources/
│       └── application-test.yml
├── docker-compose.yml
└── build.gradle
```

### API Endpoints

The API provides the following endpoints under the base URL `/api/v1`:

#### Franchise Management
- `POST /api/v1/franchises` - Create a new franchise
- `PUT /api/v1/franchises/{franchiseId}/name` - Update franchise name
- `GET /api/v1/franchises/{franchiseId}/top-stock-products` - Get top stock products by franchise

#### Branch Management
- `POST /api/v1/franchises/{franchiseId}/branches` - Add branch to franchise
- `PUT /api/v1/franchises/{franchiseId}/branches/{branchId}/name` - Update branch name
- `GET /api/v1/branches/{branchId}` - Get branch by ID

#### Product Management
- `POST /api/v1/branches/{branchId}/products` - Add product to branch
- `DELETE /api/v1/branches/{branchId}/products/{productId}` - Remove product from branch
- `PUT /api/v1/products/{productId}/stock` - Update product stock
- `PUT /api/v1/products/{productId}/name` - Update product name
- `GET /api/v1/products/{productId}` - Get product by ID

## Testing

The project includes a comprehensive test suite following Clean Architecture principles:

### Test Structure
```
src/test/java/com/nequi/franchise/
├── domain/usecase/ (Unit Tests for Use Cases)
│   ├── FranchiseUseCaseTest.java
│   ├── BranchUseCaseTest.java
│   └── ProductUseCaseTest.java
├── infrastructure/adapters/persistenceadapter/ (Unit Tests for Adapters)
│   ├── FranchisePersistenceAdapterTest.java
│   ├── BranchPersistenceAdapterTest.java
│   └── ProductPersistenceAdapterTest.java
└── integration/ (Integration Tests)
    ├── FranchiseServiceApplicationIntegrationTest.java
    └── BeanConfigurationTest.java
```

### Test Coverage
- **30 unit tests** covering all use cases and adapters
- **100% test success rate** with comprehensive error handling
- **Mockito** for dependency mocking
- **Reactor Test** for reactive stream testing
- **JUnit 5** for test framework

### Running Tests
```bash
# Run all tests
./gradlew test

# Run tests with coverage report
./gradlew test jacocoTestReport
```

## Architecture Benefits

### Clean Architecture Advantages
- **Testability**: Easy to unit test with clear boundaries
- **Maintainability**: Changes in one layer don't affect others
- **Scalability**: Easy to add new adapters or entry points
- **Independence**: Domain logic independent of frameworks
- **Flexibility**: Easy to swap implementations (database, web framework, etc.)

### Dependency Flow
```
Infrastructure → Application → Domain
     ↑              ↑           ↑
   Adapters    Configuration  Business Logic
   Entrypoints   (DI Config)   (Use Cases)
```

The arrows show dependency direction - outer layers depend on inner layers, but inner layers never depend on outer layers.
