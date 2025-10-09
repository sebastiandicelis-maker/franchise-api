package com.nequi.franchise.application.usecase.franchise;

import com.nequi.franchise.domain.exception.DuplicateEntityException;
import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.exception.ValidationException;
import com.nequi.franchise.domain.model.franchise.Franchise;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateFranchiseNameUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

    @BeforeEach
    void setUp() {
        updateFranchiseNameUseCase = new UpdateFranchiseNameUseCase(franchiseRepository);
    }

    @Test
    void shouldUpdateFranchiseNameSuccessfully() {
        // Given
        String franchiseId = "123";
        String newName = "Updated Franchise";
        Franchise existingFranchise = Franchise.builder()
                .id(franchiseId)
                .name("Old Name")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        Franchise updatedFranchise = Franchise.builder()
                .id(franchiseId)
                .name(newName)
                .createdAt(existingFranchise.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(existingFranchise));
        when(franchiseRepository.existsByName(newName)).thenReturn(Mono.just(false));
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(updatedFranchise));

        // When & Then
        StepVerifier.create(updateFranchiseNameUseCase.execute(franchiseId, newName))
                .expectNext(updatedFranchise)
                .verifyComplete();
    }

    @Test
    void shouldThrowExceptionWhenFranchiseNotFound() {
        // Given
        String franchiseId = "999";
        String newName = "New Name";

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(updateFranchiseNameUseCase.execute(franchiseId, newName))
                .expectError(FranchiseNotFoundException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenFranchiseIdIsNull() {
        // Given
        String newName = "New Name";

        // When & Then
        StepVerifier.create(updateFranchiseNameUseCase.execute(null, newName))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenFranchiseIdIsEmpty() {
        // Given
        String newName = "New Name";

        // When & Then
        StepVerifier.create(updateFranchiseNameUseCase.execute("   ", newName))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        // Given
        String franchiseId = "123";

        // When & Then
        StepVerifier.create(updateFranchiseNameUseCase.execute(franchiseId, null))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenNameIsEmpty() {
        // Given
        String franchiseId = "123";

        // When & Then
        StepVerifier.create(updateFranchiseNameUseCase.execute(franchiseId, "   "))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void shouldUpdateFranchiseNameWhenSameName() {
        // Given
        String franchiseId = "123";
        String sameName = "Same Name";
        Franchise existingFranchise = Franchise.builder()
                .id(franchiseId)
                .name(sameName)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(existingFranchise));
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(existingFranchise));

        // When & Then
        StepVerifier.create(updateFranchiseNameUseCase.execute(franchiseId, sameName))
                .expectNext(existingFranchise)
                .verifyComplete();
    }

    @Test
    void shouldThrowExceptionWhenNewNameAlreadyExists() {
        // Given
        String franchiseId = "123";
        String newName = "Existing Name";
        Franchise existingFranchise = Franchise.builder()
                .id(franchiseId)
                .name("Old Name")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(existingFranchise));
        when(franchiseRepository.existsByName(newName)).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(updateFranchiseNameUseCase.execute(franchiseId, newName))
                .expectError(DuplicateEntityException.class)
                .verify();
    }
}
