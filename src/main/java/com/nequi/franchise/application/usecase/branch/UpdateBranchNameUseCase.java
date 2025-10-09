package com.nequi.franchise.application.usecase.branch;

import com.nequi.franchise.domain.exception.BranchNotFoundException;
import com.nequi.franchise.domain.exception.DuplicateEntityException;
import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.exception.ValidationException;
import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.domain.repository.BranchRepository;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateBranchNameUseCase {
    
    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;
    
    /**
     * Updates the name of an existing branch
     * 
     * @param franchiseId the franchise ID
     * @param branchId the branch ID
     * @param newName the new branch name
     * @return Mono<Branch> the updated branch
     * @throws FranchiseNotFoundException if the franchise doesn't exist
     * @throws BranchNotFoundException if the branch doesn't exist or doesn't belong to the franchise
     * @throws ValidationException if inputs are invalid
     * @throws DuplicateEntityException if another branch with the same name already exists in the franchise
     */
    public Mono<Branch> execute(String franchiseId, String branchId, String newName) {
        log.info("Updating branch name for ID: {} in franchise: {} to: {}", branchId, franchiseId, newName);
        
        return validateInputs(franchiseId, branchId, newName)
                .then(checkFranchiseExists(franchiseId))
                .then(branchRepository.findById(branchId))
                .switchIfEmpty(Mono.error(BranchNotFoundException.byId(branchId)))
                .flatMap(branch -> validateBranchBelongsToFranchise(branch, franchiseId))
                .flatMap(branch -> checkNameUniquenessIfChanged(branch, newName))
                .flatMap(branch -> updateAndSaveBranch(branch, newName))
                .doOnSuccess(branch -> log.info("Branch name updated successfully for ID: {}", branchId))
                .doOnError(error -> log.error("Error updating branch name: {}", error.getMessage()));
    }
    
    private Mono<Void> validateInputs(String franchiseId, String branchId, String newName) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(ValidationException.invalidId("Franchise", franchiseId));
        }
        
        if (branchId == null || branchId.trim().isEmpty()) {
            return Mono.error(ValidationException.invalidId("Branch", branchId));
        }
        
        if (newName == null || newName.trim().isEmpty()) {
            return Mono.error(ValidationException.emptyName("Branch"));
        }
        
        return Mono.empty();
    }
    
    private Mono<Void> checkFranchiseExists(String franchiseId) {
        return franchiseRepository.existsById(franchiseId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(FranchiseNotFoundException.byId(franchiseId));
                    }
                    return Mono.empty();
                });
    }
    
    private Mono<Branch> validateBranchBelongsToFranchise(Branch branch, String franchiseId) {
        if (!branch.belongsToFranchise(franchiseId)) {
            return Mono.error(BranchNotFoundException.byNameAndFranchise(branch.getName(), franchiseId));
        }
        return Mono.just(branch);
    }
    
    private Mono<Branch> checkNameUniquenessIfChanged(Branch branch, String newName) {
        String trimmedNewName = newName.trim();
        
        // If the name hasn't changed, no need to check uniqueness
        if (branch.getName().equals(trimmedNewName)) {
            return Mono.just(branch);
        }
        
        return branchRepository.existsByNameAndFranchiseId(trimmedNewName, branch.getFranchiseId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(DuplicateEntityException.branch(trimmedNewName, branch.getFranchiseId()));
                    }
                    return Mono.just(branch);
                });
    }
    
    private Mono<Branch> updateAndSaveBranch(Branch branch, String newName) {
        branch.updateName(newName.trim());
        return branchRepository.save(branch);
    }
}
