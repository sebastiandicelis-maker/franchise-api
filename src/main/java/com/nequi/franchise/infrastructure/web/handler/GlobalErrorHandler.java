package com.nequi.franchise.infrastructure.web.handler;

import com.nequi.franchise.domain.exception.DomainException;
import com.nequi.franchise.domain.exception.DuplicateEntityException;
import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.exception.ValidationException;
import com.nequi.franchise.infrastructure.web.dto.response.ErrorResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

@Slf4j
@Component
@Order(-2)
@RequiredArgsConstructor
public class GlobalErrorHandler implements ErrorWebExceptionHandler {
    
    private final ObjectMapper objectMapper;
    
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        String correlationId = UUID.randomUUID().toString();
        String path = exchange.getRequest().getPath().value();
        
        log.error("Error occurred [correlationId: {}] [path: {}]: {}", correlationId, path, ex.getMessage(), ex);
        
        ErrorResponse errorResponse = buildErrorResponse(ex, path, correlationId);
        
        exchange.getResponse().setStatusCode(HttpStatus.valueOf(errorResponse.getStatus()));
        exchange.getResponse().getHeaders().add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        exchange.getResponse().getHeaders().add("X-Correlation-ID", correlationId);
        
        try {
            String responseBody = objectMapper.writeValueAsString(errorResponse);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(responseBody.getBytes());
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (JsonProcessingException jsonEx) {
            log.error("Error serializing error response [correlationId: {}]: {}", correlationId, jsonEx.getMessage());
            return exchange.getResponse().setComplete();
        }
    }
    
    private ErrorResponse buildErrorResponse(Throwable ex, String path, String correlationId) {
        if (ex instanceof FranchiseNotFoundException) {
            return createErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), path, correlationId);
        }
        
        if (ex instanceof DuplicateEntityException) {
            return createErrorResponse(HttpStatus.CONFLICT, ex.getMessage(), path, correlationId);
        }
        
        if (ex instanceof ValidationException) {
            return createErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), path, correlationId);
        }
        
        if (ex instanceof IllegalArgumentException) {
            // This typically comes from Bean Validation in handlers
            return createErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), path, correlationId);
        }
        
        if (ex instanceof DomainException) {
            return createErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), path, correlationId);
        }
        
        // Handle web exchange binding errors
        if (ex.getMessage() != null && ex.getMessage().contains("JSON")) {
            return createErrorResponse(HttpStatus.BAD_REQUEST, "Invalid JSON format in request body", path, correlationId);
        }
        
        // For any other exception, return a generic internal server error
        log.error("Unexpected error [correlationId: {}]: ", correlationId, ex);
        return createErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR, 
            "An internal server error occurred. Please contact support with correlation ID: " + correlationId, 
            path, 
            correlationId
        );
    }
    
    private ErrorResponse createErrorResponse(HttpStatus status, String message, String path, String correlationId) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .details(Collections.emptyList())
                .build();
    }
    
    private ErrorResponse createValidationErrorResponse(HttpStatus status, String message, String path, 
                                                       String field, Object rejectedValue, String correlationId) {
        ErrorResponse.ErrorDetail detail = ErrorResponse.ErrorDetail.builder()
                .field(field)
                .message(message)
                .rejectedValue(rejectedValue)
                .build();
        
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message("Validation failed")
                .path(path)
                .details(Collections.singletonList(detail))
                .build();
    }
}
