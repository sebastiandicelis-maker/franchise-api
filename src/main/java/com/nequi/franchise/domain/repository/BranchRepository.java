package com.nequi.franchise.domain.repository;

import com.nequi.franchise.domain.model.branch.Branch;
import reactor.core.publisher.Mono;

public interface BranchRepository {
    
    /**
     * Saves a branch entity
     * 
     * @param branch the branch to save
     * @return Mono<Branch> the saved branch
     */
    Mono<Branch> save(Branch branch);
    
    /**
     * Finds a branch by its ID
     * 
     * @param id the branch ID
     * @return Mono<Branch> the found branch or empty if not found
     */
    Mono<Branch> findById(String id);
    
    /**
     * Checks if a branch exists by ID
     * 
     * @param id the branch ID
     * @return Mono<Boolean> true if exists, false otherwise
     */
    Mono<Boolean> existsById(String id);
    
    /**
     * Checks if a branch with the given name exists in the specified franchise
     * 
     * @param name the branch name
     * @param franchiseId the franchise ID
     * @return Mono<Boolean> true if exists, false otherwise
     */
    Mono<Boolean> existsByNameAndFranchiseId(String name, String franchiseId);
    
    /**
     * Deletes a branch by ID
     * 
     * @param id the branch ID
     * @return Mono<Void> completion signal
     */
    Mono<Void> deleteById(String id);
}
