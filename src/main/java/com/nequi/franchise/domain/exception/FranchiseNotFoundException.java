package com.nequi.franchise.domain.exception;

public class FranchiseNotFoundException extends DomainException {
    
    public FranchiseNotFoundException(String franchiseId) {
        super("Franchise with ID " + franchiseId + " not found");
    }
    
    public static FranchiseNotFoundException byId(String id) {
        return new FranchiseNotFoundException(id);
    }
}
