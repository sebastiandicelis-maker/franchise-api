package com.nequi.franchise.domain.exception;

public class DuplicateEntityException extends DomainException {
    
    public DuplicateEntityException(String entityType, String identifier) {
        super(entityType + " with " + identifier + " already exists");
    }
    
    public static DuplicateEntityException franchise(String name) {
        return new DuplicateEntityException("Franchise", "name '" + name + "'");
    }
    
    public static DuplicateEntityException branch(String name, String franchiseId) {
        return new DuplicateEntityException("Branch", "name '" + name + "' in franchise ID '" + franchiseId + "'");
    }
    
    public static DuplicateEntityException product(String name, String branchId) {
        return new DuplicateEntityException("Product", "name '" + name + "' in branch ID '" + branchId + "'");
    }
}
