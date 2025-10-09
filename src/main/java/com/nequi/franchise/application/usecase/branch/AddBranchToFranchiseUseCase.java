package com.nequi.franchise.application.usecase.branch;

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

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddBranchToFranchiseUseCase {
    
    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    
    /**
     * Adds a new branch to an existing franchise
     * 
     * @param franchiseId the franchise ID
     * @param branchName the branch name
     * @return Mono<Branch> the created branch
     * @throws FranchiseNotFoundException if the franchise doesn't exist
     * @throws ValidationException if inputs are invalid
     * @throws DuplicateEntityException if a branch with the same name already exists in the franchise
     */
    public Mono<Branch> execute(String franchiseId, String branchName) {
        log.info("Adding branch '{}' to franchise ID: {}", branchName, franchiseId);
        
        return validateInputs(franchiseId, branchName)
                .then(checkFranchiseExists(franchiseId))
                .then(checkBranchNameUniqueness(franchiseId, branchName))
                .then(createAndSaveBranch(franchiseId, branchName))
                .flatMap(this::updateFranchiseWithBranch)
                .doOnSuccess(branch -> log.info("Branch created successfully with ID: {} for franchise: {}", 
                    branch.getId(), franchiseId))
                .doOnError(error -> log.error("Error adding branch to franchise: {}", error.getMessage()));
    }
    
    private Mono<Void> validateInputs(String franchiseId, String branchName) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(ValidationException.invalidId("Franchise", franchiseId));
        }
        
        if (branchName == null || branchName.trim().isEmpty()) {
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
    
    private Mono<Void> checkBranchNameUniqueness(String franchiseId, String branchName) {
        return branchRepository.existsByNameAndFranchiseId(branchName.trim(), franchiseId)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(DuplicateEntityException.branch(branchName.trim(), franchiseId));
                    }
                    return Mono.empty();
                });
    }
    
    private Mono<Branch> createAndSaveBranch(String franchiseId, String branchName) {
        Branch branch = Branch.builder()
                .name(branchName.trim())
                .franchiseId(franchiseId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return branchRepository.save(branch);
    }
    
    private Mono<Branch> updateFranchiseWithBranch(Branch branch) {
        return franchiseRepository.findById(branch.getFranchiseId())
                .switchIfEmpty(Mono.error(FranchiseNotFoundException.byId(branch.getFranchiseId())))
                .flatMap(franchise -> {
                    franchise.addBranch(branch.getId());
                    return franchiseRepository.save(franchise);
                })
                .then(Mono.just(branch));
    }
}
