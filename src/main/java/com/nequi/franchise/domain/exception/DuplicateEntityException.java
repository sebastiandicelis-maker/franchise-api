package com.nequi.franchise.domain.exception;

public class DuplicateEntityException extends DomainException {
    
    public DuplicateEntityException(String entityType, String identifier) {
        super(entityType + " with " + identifier + " already exists");
    }
    
    public static DuplicateEntityException franchise(String name) {
        return new DuplicateEntityException("Franchise", "name '" + name + "'");
    }
}
