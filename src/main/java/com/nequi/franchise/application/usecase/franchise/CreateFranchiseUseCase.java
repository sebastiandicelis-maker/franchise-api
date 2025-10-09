package com.nequi.franchise.application.usecase.franchise;

import com.nequi.franchise.domain.exception.DuplicateEntityException;
import com.nequi.franchise.domain.exception.ValidationException;
import com.nequi.franchise.domain.model.franchise.Franchise;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateFranchiseUseCase {
    
    private final FranchiseRepository franchiseRepository;
    
    /**
     * Creates a new franchise with the given name
     * 
     * @param name the franchise name
     * @return Mono<Franchise> the created franchise
     * @throws ValidationException if the name is invalid
     * @throws DuplicateEntityException if a franchise with the same name already exists
     */
    public Mono<Franchise> execute(String name) {
        log.info("Creating franchise with name: {}", name);
        
        return validateFranchiseName(name)
                .flatMap(validatedName -> checkFranchiseNameUniqueness(validatedName))
                .flatMap(validatedName -> createAndSaveFranchise(validatedName))
                .doOnSuccess(franchise -> {
                    if (franchise != null) {
                        log.info("Franchise created successfully with ID: {}", franchise.getId());
                    }
                })
                .doOnError(error -> log.error("Error creating franchise: {}", error.getMessage()));
    }
    
    private Mono<String> validateFranchiseName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Mono.error(ValidationException.emptyName("Franchise"));
        }
        return Mono.just(name.trim());
    }
    
    private Mono<String> checkFranchiseNameUniqueness(String name) {
        log.debug("Checking uniqueness for name: {}", name);
        return franchiseRepository.existsByName(name)
                .flatMap(exists -> {
                    log.debug("Exists check result: {}", exists);
                    if (exists) {
                        log.debug("Throwing DuplicateEntityException for name: {}", name);
                        return Mono.error(DuplicateEntityException.franchise(name));
                    }
                    log.debug("Name is unique, continuing...");
                    return Mono.just(name);
                });
    }
    
    private Mono<Franchise> createAndSaveFranchise(String name) {
        Franchise franchise = Franchise.builder()
                .name(name.trim())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return franchiseRepository.save(franchise);
    }
}
