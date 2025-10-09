package com.nequi.franchise.domain.exception;

public class ValidationException extends DomainException {
    
    public ValidationException(String message) {
        super(message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static ValidationException emptyName(String entityType) {
        return new ValidationException(
            String.format("%s name cannot be empty or null", entityType)
        );
    }
    
    public static ValidationException invalidId(String entityType, String id) {
        return new ValidationException(
            String.format("Invalid %s ID: %s", entityType, id)
        );
    }
    
    public static ValidationException requiredField(String fieldName) {
        return new ValidationException(
            String.format("Required field '%s' is missing or invalid", fieldName)
        );
    }
}
