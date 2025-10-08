plugins {
    id("org.springframework.boot") version "3.5.6"
    id("io.spring.dependency-management") version "1.1.4"
    id("java")
}

group = "co.com.nequi.franchise"
version = "0.0.1-SNAPSHOT"
description = "SpringBoot API for franchise management"

java {
    sourceCompatibility = JavaVersion.VERSION_17
}

configurations {
    compileOnly {
        extendsFrom(annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Spring WebFlux for reactive programming
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    
    // MongoDB Reactive support
    implementation("org.springframework.boot:spring-boot-starter-data-mongodb-reactive")
    
    // Validation support
    implementation("org.springframework.boot:spring-boot-starter-validation")
    
    // Actuator for health checks and monitoring
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    
    // OpenAPI/Swagger documentation
    implementation("org.springdoc:springdoc-openapi-starter-webflux-ui:2.3.0")
    
    // Lombok for reducing boilerplate code
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    
    // Test dependencies
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.projectreactor:reactor-test")
    testImplementation("org.testcontainers:mongodb")
    testImplementation("org.testcontainers:junit-jupiter")
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}