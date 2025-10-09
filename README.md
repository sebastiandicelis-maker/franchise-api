# Franchise Management API

A reactive REST API for managing franchise networks built with Spring WebFlux and Clean Architecture principles.

## Overview

This API provides comprehensive management capabilities for franchise networks, including franchise creation, branch operations, and product inventory management. The application follows Hexagonal Architecture principles with clear separation of concerns.

## Technology Stack

- **Java 17** - Programming language
- **Spring Boot 3.5.6** - Application framework
- **Spring WebFlux** - Reactive web framework
- **MongoDB** - NoSQL database for reactive operations
- **Gradle** - Build tool
- **Docker** - Containerization platform
- **OpenAPI 3** - API documentation
- **Lombok** - Code generation
- **Bean Validation** - Request validation
- **Spring Boot Actuator** - Health checks and monitoring

## Architecture

The application follows Clean Architecture (Hexagonal Architecture) principles with clear separation of concerns:

```
├── Domain Layer (Core Business Logic)
│   ├── Entities (Franchise, Branch, Product, TopStockProduct)
│   ├── Repository Interfaces
│   └── Domain Exceptions
├── Application Layer (Use Cases)
│   ├── Franchise Use Cases (Create, Update Name, Get Top Stock Products)
│   ├── Branch Use Cases (Add, Update Name)
│   └── Product Use Cases (Add, Remove, Update Stock, Update Name)
└── Infrastructure Layer
    ├── Web (Handlers, Routers, DTOs, Mappers)
    ├── Database (MongoDB Adapters, Entities, Mappers)
    └── Configuration (Application, Health, OpenAPI, Web)
```

### Key Features

- **Reactive Programming**: Full reactive stack using Spring WebFlux and Project Reactor
- **Clean Architecture**: Clear separation between domain, application, and infrastructure layers
- **MongoDB Integration**: Reactive MongoDB with automatic index creation and validation
- **API Documentation**: Complete OpenAPI 3 documentation with Swagger UI
- **Health Monitoring**: Comprehensive health checks and application metrics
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
   - API: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - Health Check: http://localhost:8080/actuator/health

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

- **Reactive Architecture**: Spring WebFlux with Project Reactor
- **Database Integration**: MongoDB Atlas with reactive drivers
- **API Documentation**: Complete OpenAPI 3 with Swagger UI
- **Health Monitoring**: Spring Boot Actuator with comprehensive metrics
- **Testing Framework**: JUnit 5 with reactive testing support
- **Containerization**: Docker/Podman Compose for easy deployment

### Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/nequi/franchise/
│   │       ├── FranchiseServiceApplication.java
│   │       ├── application/
│   │       │   └── usecase/
│   │       │       ├── franchise/ (Create, Update Name, Get Top Stock)
│   │       │       ├── branch/ (Add, Update Name)
│   │       │       └── product/ (Add, Remove, Update Stock, Update Name)
│   │       ├── domain/
│   │       │   ├── model/ (Franchise, Branch, Product, TopStockProduct)
│   │       │   ├── repository/ (Interfaces)
│   │       │   └── exception/ (Domain Exceptions)
│   │       └── infrastructure/
│   │           ├── config/ (Application, Health, OpenAPI, Web)
│   │           ├── repository/ (MongoDB Adapters, Entities, Mappers)
│   │           └── web/ (Handlers, Routers, DTOs, Mappers)
│   └── resources/
│       └── application.yml
├── test/
│   ├── java/ (Unit Tests)
│   └── resources/
│       └── application-test.yml
├── docker-compose.yml
└── build.gradle.kts
```