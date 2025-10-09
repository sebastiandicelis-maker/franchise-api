package com.nequi.franchise.application.usecase.branch;

import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.domain.model.franchise.Franchise;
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
class AddBranchToFranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private BranchRepository branchRepository;

    private AddBranchToFranchiseUseCase addBranchToFranchiseUseCase;

    @BeforeEach
    void setUp() {
        addBranchToFranchiseUseCase = new AddBranchToFranchiseUseCase(franchiseRepository, branchRepository);
    }

    @Test
    void shouldAddBranchToFranchiseSuccessfully() {
        // Given
        String franchiseId = "franchise-123";
        String branchName = "Downtown Branch";
        
        Branch savedBranch = Branch.builder()
                .id("branch-123")
                .name(branchName)
                .franchiseId(franchiseId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
                
        Franchise existingFranchise = Franchise.builder()
                .id(franchiseId)
                .name("Test Franchise")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Mock setup
        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.existsByNameAndFranchiseId(branchName, franchiseId)).thenReturn(Mono.just(false));
        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(savedBranch));
        when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(existingFranchise));
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(Mono.just(existingFranchise));

        // When & Then
        StepVerifier.create(addBranchToFranchiseUseCase.execute(franchiseId, branchName))
                .expectNext(savedBranch)
                .verifyComplete();
    }
}