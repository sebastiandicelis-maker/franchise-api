# Franchise Management API

A reactive REST API for managing franchise networks built with Spring WebFlux and Clean Architecture principles.

## Overview

This API provides comprehensive management capabilities for franchise networks, including franchise creation, branch operations, and product inventory management. The application follows Clean Architecture (Hexagonal Architecture) principles with clear separation of concerns.

## Technology Stack

- **Java 17** - Programming language
- **Spring Boot 3.5.6** - Application framework
- **Spring WebFlux** - Reactive web framework
- **MongoDB** - NoSQL database for reactive operations
- **Gradle** - Build tool
- **OpenAPI 3** - API documentation
- **Lombok** - Code generation
- **Bean Validation** - Request validation
- **Spring Boot Actuator** - Health checks and monitoring

## Architecture

The application follows Clean Architecture principles with clear separation of concerns:

```
├── Domain Layer (Core Business Logic)
│   ├── Entities (Franchise, Branch, Product)
│   ├── Repository Interfaces
│   └── Domain Exceptions
├── Application Layer (Use Cases)
│   └── Business Use Cases
└── Infrastructure Layer
    ├── Web (Controllers, DTOs, Handlers)
    ├── Database (MongoDB Adapters)
    └── Configuration
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Gradle 7.0+
- MongoDB 4.4+ (or Docker for local development)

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
   - API: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - Health Check: http://localhost:8080/actuator/health

## Current Implementation Status

### ✅ Completed Features (HU-001)

- **Technical Base Setup**: Spring WebFlux configuration with reactive programming support
- **Database Integration**: MongoDB reactive configuration with automatic index creation
- **API Documentation**: OpenAPI/Swagger integration for interactive API documentation
- **Health Monitoring**: Spring Boot Actuator for application health checks and monitoring
- **Testing Framework**: Basic testing configuration with JUnit 5 and TestContainers support
- **Build System**: Gradle build configuration with all necessary dependencies

### Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/nequi/franchise/
│   │       ├── web/
│   │       │   └── FranchiseServiceApplication.java
│   │       └── infrastructure/
│   │           ├── config/
│   │           └── web/
│   └── resources/
│       └── application.yml
└── test/
    ├── java/
    └── resources/
        └── application-test.yml
```