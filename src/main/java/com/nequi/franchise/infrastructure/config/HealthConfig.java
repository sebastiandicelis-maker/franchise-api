package com.nequi.franchise.infrastructure.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.boot.actuate.info.InfoEndpoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

@Configuration
public class HealthConfig {
    
    @Bean
    public HealthIndicator franchiseApiHealthIndicator(ReactiveMongoTemplate mongoTemplate) {
        return () -> {
            try {
                // Test MongoDB connectivity
                mongoTemplate.getCollectionNames()
                    .collectList()
                    .block(java.time.Duration.ofSeconds(5));
                
                return Health.up()
                    .withDetail("status", "Franchise API is running")
                    .withDetail("timestamp", LocalDateTime.now())
                    .withDetail("database", "MongoDB connection successful")
                    .build();
            } catch (Exception e) {
                return Health.down()
                    .withDetail("status", "Franchise API has issues")
                    .withDetail("timestamp", LocalDateTime.now())
                    .withDetail("error", e.getMessage())
                    .build();
            }
        };
    }
    
    @Bean
    public InfoContributor franchiseApiInfoContributor() {
        return builder -> builder
            .withDetail("app", Map.of(
                "name", "Franchise Management API",
                "description", "Reactive API for managing franchise networks",
                "version", "1.0.0",
                "architecture", "Clean Architecture with Spring WebFlux"
            ))
            .withDetail("features", Map.of(
                "reactive", "Spring WebFlux",
                "database", "MongoDB Reactive",
                "documentation", "OpenAPI 3.0",
                "validation", "Bean Validation",
                "errorHandling", "Global Error Handler"
            ))
            .withDetail("endpoints", Map.of(
                "franchises", 2,
                "total", 2
            ));
    }
}
