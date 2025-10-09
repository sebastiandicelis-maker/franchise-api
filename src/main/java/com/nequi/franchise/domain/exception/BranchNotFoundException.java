package com.nequi.franchise.domain.exception;

public class BranchNotFoundException extends DomainException {
    
    private static final String ENTITY_TYPE = "Branch";
    
    public BranchNotFoundException(String message) {
        super(message);
    }
    
    public static BranchNotFoundException byId(String id) {
        return new BranchNotFoundException(String.format("%s not found with ID: %s", ENTITY_TYPE, id));
    }
    
    public static BranchNotFoundException byNameAndFranchise(String name, String franchiseId) {
        return new BranchNotFoundException(String.format("%s not found with name '%s' in franchise ID: %s", 
            ENTITY_TYPE, name, franchiseId));
    }
    
    public static BranchNotFoundException inFranchise(String branchId, String franchiseId) {
        return new BranchNotFoundException(String.format("%s with ID '%s' does not belong to franchise ID: %s", 
            ENTITY_TYPE, branchId, franchiseId));
    }
}
