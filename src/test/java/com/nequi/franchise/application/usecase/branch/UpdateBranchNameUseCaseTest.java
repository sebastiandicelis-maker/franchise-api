package com.nequi.franchise.application.usecase.branch;

import com.nequi.franchise.domain.exception.BranchNotFoundException;
import com.nequi.franchise.domain.exception.DuplicateEntityException;
import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.domain.repository.BranchRepository;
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
class UpdateBranchNameUseCaseTest {

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private FranchiseRepository franchiseRepository;

    private UpdateBranchNameUseCase updateBranchNameUseCase;

    @BeforeEach
    void setUp() {
        updateBranchNameUseCase = new UpdateBranchNameUseCase(branchRepository, franchiseRepository);
    }

    @Test
    void shouldUpdateBranchNameSuccessfully() {
        // Given
        String franchiseId = "franchise-123";
        String branchId = "branch-123";
        String newName = "Updated Branch Name";
        
        Branch existingBranch = Branch.builder()
                .id(branchId)
                .name("Old Branch Name")
                .franchiseId(franchiseId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
                
        Branch updatedBranch = Branch.builder()
                .id(branchId)
                .name(newName)
                .franchiseId(franchiseId)
                .createdAt(existingBranch.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        // Mock setup
        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.findById(branchId)).thenReturn(Mono.just(existingBranch));
        when(branchRepository.existsByNameAndFranchiseId(newName, franchiseId)).thenReturn(Mono.just(false));
        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(updatedBranch));

        // When & Then
        StepVerifier.create(updateBranchNameUseCase.execute(franchiseId, branchId, newName))
                .expectNextMatches(branch -> 
                    branch.getId().equals(branchId) && 
                    branch.getName().equals(newName))
                .verifyComplete();
    }

    @Test
    void shouldUpdateBranchNameWhenSameName() {
        // Given
        String franchiseId = "franchise-123";
        String branchId = "branch-123";
        String sameName = "Same Branch Name";
        
        Branch existingBranch = Branch.builder()
                .id(branchId)
                .name(sameName)
                .franchiseId(franchiseId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Mock setup
        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.findById(branchId)).thenReturn(Mono.just(existingBranch));
        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(existingBranch));

        // When & Then
        StepVerifier.create(updateBranchNameUseCase.execute(franchiseId, branchId, sameName))
                .expectNext(existingBranch)
                .verifyComplete();
    }

    @Test
    void shouldThrowExceptionWhenBranchDoesNotExist() {
        // Given
        String franchiseId = "franchise-123";
        String branchId = "non-existent-branch";
        String newName = "New Branch Name";

        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.findById(branchId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(updateBranchNameUseCase.execute(franchiseId, branchId, newName))
                .expectError(BranchNotFoundException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenBranchDoesNotBelongToFranchise() {
        // Given
        String franchiseId = "franchise-123";
        String branchId = "branch-123";
        String newName = "New Branch Name";
        
        Branch existingBranch = Branch.builder()
                .id(branchId)
                .name("Old Branch Name")
                .franchiseId("different-franchise-id")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.findById(branchId)).thenReturn(Mono.just(existingBranch));

        // When & Then
        StepVerifier.create(updateBranchNameUseCase.execute(franchiseId, branchId, newName))
                .expectError(BranchNotFoundException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenBranchNameAlreadyExists() {
        // Given
        String franchiseId = "franchise-123";
        String branchId = "branch-123";
        String newName = "Existing Branch Name";
        
        Branch existingBranch = Branch.builder()
                .id(branchId)
                .name("Old Branch Name")
                .franchiseId(franchiseId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.findById(branchId)).thenReturn(Mono.just(existingBranch));
        when(branchRepository.existsByNameAndFranchiseId(newName, franchiseId)).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(updateBranchNameUseCase.execute(franchiseId, branchId, newName))
                .expectError(DuplicateEntityException.class)
                .verify();
    }
}