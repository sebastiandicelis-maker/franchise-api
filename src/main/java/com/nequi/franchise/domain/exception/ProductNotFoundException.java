package com.nequi.franchise.domain.exception;

public class ProductNotFoundException extends DomainException {
    
    public ProductNotFoundException(String message) {
        super(message);
    }
    
    public static ProductNotFoundException byId(String id) {
        return new ProductNotFoundException("Product not found with ID: " + id);
    }
    
    public static ProductNotFoundException byNameAndBranch(String name, String branchId) {
        return new ProductNotFoundException("Product not found with name '" + name + "' in branch ID '" + branchId + "'");
    }
}
