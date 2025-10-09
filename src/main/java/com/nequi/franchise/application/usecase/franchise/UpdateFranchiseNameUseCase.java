package com.nequi.franchise.application.usecase.franchise;

import com.nequi.franchise.domain.exception.DuplicateEntityException;
import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.exception.ValidationException;
import com.nequi.franchise.domain.model.franchise.Franchise;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateFranchiseNameUseCase {
    
    private final FranchiseRepository franchiseRepository;
    
    /**
     * Updates the name of an existing franchise
     * 
     * @param franchiseId the franchise ID
     * @param newName the new franchise name
     * @return Mono<Franchise> the updated franchise
     * @throws FranchiseNotFoundException if the franchise doesn't exist
     * @throws ValidationException if the new name is invalid
     * @throws DuplicateEntityException if another franchise with the same name already exists
     */
    public Mono<Franchise> execute(String franchiseId, String newName) {
        log.info("Updating franchise name for ID: {} to: {}", franchiseId, newName);
        
        return validateInputs(franchiseId, newName)
                .flatMap(inputs -> franchiseRepository.findById(inputs.getFranchiseId()))
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(franchiseId)))
                .flatMap(franchise -> checkNameUniquenessIfChanged(franchise, newName))
                .flatMap(franchise -> updateAndSaveFranchise(franchise, newName))
                .doOnSuccess(franchise -> {
                    if (franchise != null) {
                        log.info("Franchise name updated successfully for ID: {}", franchiseId);
                    }
                })
                .doOnError(error -> log.error("Error updating franchise name: {}", error.getMessage()));
    }
    
    private Mono<ValidationInputs> validateInputs(String franchiseId, String newName) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(ValidationException.invalidId("Franchise", franchiseId));
        }
        
        if (newName == null || newName.trim().isEmpty()) {
            return Mono.error(ValidationException.emptyName("Franchise"));
        }
        
        return Mono.just(new ValidationInputs(franchiseId.trim(), newName.trim()));
    }
    
    private static class ValidationInputs {
        private final String franchiseId;
        private final String newName;
        
        public ValidationInputs(String franchiseId, String newName) {
            this.franchiseId = franchiseId;
            this.newName = newName;
        }
        
        public String getFranchiseId() {
            return franchiseId;
        }
        
        public String getNewName() {
            return newName;
        }
    }
    
    private Mono<Franchise> checkNameUniquenessIfChanged(Franchise franchise, String newName) {
        String trimmedNewName = newName.trim();
        
        // If the name hasn't changed, no need to check uniqueness
        if (franchise.getName().equals(trimmedNewName)) {
            return Mono.just(franchise);
        }
        
        return franchiseRepository.existsByName(trimmedNewName)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(DuplicateEntityException.franchise(trimmedNewName));
                    }
                    return Mono.just(franchise);
                });
    }
    
    private Mono<Franchise> updateAndSaveFranchise(Franchise franchise, String newName) {
        franchise.updateName(newName.trim());
        return franchiseRepository.save(franchise);
    }
}
