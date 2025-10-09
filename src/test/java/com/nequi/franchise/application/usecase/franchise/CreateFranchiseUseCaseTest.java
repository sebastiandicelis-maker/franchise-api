package com.nequi.franchise.application.usecase.franchise;

import com.nequi.franchise.domain.exception.DuplicateEntityException;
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
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateFranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private CreateFranchiseUseCase createFranchiseUseCase;

    @BeforeEach
    void setUp() {
        createFranchiseUseCase = new CreateFranchiseUseCase(franchiseRepository);
    }

    @Test
    void shouldCreateFranchiseSuccessfully() {
        // Given
        String franchiseName = "Test Franchise";
        
        Franchise savedFranchise = Franchise.builder()
                .id("123")
                .name(franchiseName)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Mock setup
        when(franchiseRepository.existsByName(franchiseName)).thenReturn(Mono.just(false));
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(savedFranchise));

        // When & Then
        StepVerifier.create(createFranchiseUseCase.execute(franchiseName))
                .expectNext(savedFranchise)
                .verifyComplete();
    }

    @Test
    void shouldThrowExceptionWhenFranchiseAlreadyExists() {
        // Given
        String franchiseName = "Existing Franchise";

        when(franchiseRepository.existsByName(any(String.class))).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(createFranchiseUseCase.execute(franchiseName))
                .expectError(DuplicateEntityException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        // When & Then
        StepVerifier.create(createFranchiseUseCase.execute(null))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenNameIsEmpty() {
        // When & Then
        StepVerifier.create(createFranchiseUseCase.execute("   "))
                .expectError(ValidationException.class)
                .verify();
    }
}
