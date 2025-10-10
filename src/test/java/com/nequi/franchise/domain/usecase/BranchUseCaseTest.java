package com.nequi.franchise.domain.usecase;

import com.nequi.franchise.domain.exceptions.BusinessException;
import com.nequi.franchise.domain.exceptions.TechnicalException;
import com.nequi.franchise.domain.model.Branch;
import com.nequi.franchise.domain.spi.BranchPersistencePort;
import com.nequi.franchise.domain.spi.FranchisePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BranchUseCaseTest {

	@Mock
	private BranchPersistencePort branchPersistencePort;

	@Mock
	private FranchisePersistencePort franchisePersistencePort;

	private BranchUseCase branchUseCase;

	@BeforeEach
	void setUp() {
		branchUseCase = new BranchUseCase(branchPersistencePort, franchisePersistencePort);
	}

	@Test
	void shouldUpdateBranchNameSuccessfully() {
		// Given
		String branchId = "123";
		String newName = "Updated Branch";
		Branch existingBranch = new Branch(branchId, "Old Name", "franchise123", List.of(), LocalDateTime.now(), LocalDateTime.now());
		Branch updatedBranch = new Branch(branchId, newName, "franchise123", List.of(), LocalDateTime.now(), LocalDateTime.now());

		when(branchPersistencePort.findById(branchId)).thenReturn(Mono.just(existingBranch));
		when(branchPersistencePort.save(any(Branch.class))).thenReturn(Mono.just(updatedBranch));

		// When & Then
		StepVerifier.create(branchUseCase.updateBranchName(branchId, newName))
				.expectNext(updatedBranch)
				.verifyComplete();
	}

	@Test
	void shouldGetBranchByIdSuccessfully() {
		// Given
		String branchId = "123";
		Branch expectedBranch = new Branch(branchId, "Test Branch", "franchise123", List.of(), LocalDateTime.now(), LocalDateTime.now());

		when(branchPersistencePort.findById(branchId)).thenReturn(Mono.just(expectedBranch));

		// When & Then
		StepVerifier.create(branchUseCase.getBranchById(branchId))
				.expectNext(expectedBranch)
				.verifyComplete();
	}

	@Test
	void shouldThrowBusinessExceptionWhenBranchNotFoundById() {
		// Given
		String branchId = "123";

		when(branchPersistencePort.findById(branchId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(branchUseCase.getBranchById(branchId))
				.expectError(BusinessException.class)
				.verify();
	}

	@Test
	void shouldHandleTechnicalExceptionWhenPersistenceFails() {
		// Given
		String branchId = "123";
		String newName = "Updated Branch";

		when(branchPersistencePort.findById(branchId)).thenReturn(Mono.error(new RuntimeException("Database error")));

		// When & Then
		StepVerifier.create(branchUseCase.updateBranchName(branchId, newName))
				.expectError(RuntimeException.class)
				.verify();
	}
}
