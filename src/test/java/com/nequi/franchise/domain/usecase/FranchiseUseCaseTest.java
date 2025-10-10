package com.nequi.franchise.domain.usecase;

import com.nequi.franchise.domain.api.FranchiseServicePort;
import com.nequi.franchise.domain.exceptions.BusinessException;
import com.nequi.franchise.domain.exceptions.TechnicalException;
import com.nequi.franchise.domain.model.Branch;
import com.nequi.franchise.domain.model.Franchise;
import com.nequi.franchise.domain.model.Product;
import com.nequi.franchise.domain.model.TopStockProduct;
import com.nequi.franchise.domain.spi.BranchPersistencePort;
import com.nequi.franchise.domain.spi.FranchisePersistencePort;
import com.nequi.franchise.domain.spi.ProductPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseUseCaseTest {

	@Mock
	private FranchisePersistencePort franchisePersistencePort;

	@Mock
	private BranchPersistencePort branchPersistencePort;

	@Mock
	private ProductPersistencePort productPersistencePort;

	private FranchiseUseCase franchiseUseCase;

	@BeforeEach
	void setUp() {
		franchiseUseCase = new FranchiseUseCase(franchisePersistencePort, productPersistencePort);
	}

	@Test
	void shouldCreateFranchiseSuccessfully() {
		// Given
		String franchiseName = "Test Franchise";
		Franchise expectedFranchise = new Franchise("123", franchiseName, List.of(), LocalDateTime.now(), LocalDateTime.now());

		when(franchisePersistencePort.existsByName(franchiseName)).thenReturn(Mono.just(false));
		when(franchisePersistencePort.save(any(Franchise.class))).thenReturn(Mono.just(expectedFranchise));

		// When & Then
		StepVerifier.create(franchiseUseCase.createFranchise(franchiseName))
				.expectNext(expectedFranchise)
				.verifyComplete();
	}

	@Test
	void shouldThrowBusinessExceptionWhenFranchiseAlreadyExists() {
		// Given
		String franchiseName = "Existing Franchise";

		when(franchisePersistencePort.existsByName(franchiseName)).thenReturn(Mono.just(true));

		// When & Then
		StepVerifier.create(franchiseUseCase.createFranchise(franchiseName))
				.expectError(BusinessException.class)
				.verify();
	}

	@Test
	void shouldUpdateFranchiseNameSuccessfully() {
		// Given
		String franchiseId = "123";
		String newName = "Updated Franchise";
		Franchise existingFranchise = new Franchise(franchiseId, "Old Name", List.of(), LocalDateTime.now(), LocalDateTime.now());
		Franchise updatedFranchise = new Franchise(franchiseId, newName, List.of(), LocalDateTime.now(), LocalDateTime.now());

		when(franchisePersistencePort.findById(franchiseId)).thenReturn(Mono.just(existingFranchise));
		when(franchisePersistencePort.existsByName(newName)).thenReturn(Mono.just(false));
		when(franchisePersistencePort.save(any(Franchise.class))).thenReturn(Mono.just(updatedFranchise));

		// When & Then
		StepVerifier.create(franchiseUseCase.updateFranchiseName(franchiseId, newName))
				.expectNext(updatedFranchise)
				.verifyComplete();
	}

	@Test
	void shouldThrowBusinessExceptionWhenFranchiseNotFound() {
		// Given
		String franchiseId = "123";
		String newName = "Updated Franchise";

		when(franchisePersistencePort.findById(franchiseId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(franchiseUseCase.updateFranchiseName(franchiseId, newName))
				.expectError(BusinessException.class)
				.verify();
	}


	@Test
	void shouldHandleTechnicalExceptionWhenPersistenceFails() {
		// Given
		String franchiseName = "Test Franchise";

		when(franchisePersistencePort.existsByName(franchiseName)).thenReturn(Mono.error(new RuntimeException("Database error")));

		// When & Then
		StepVerifier.create(franchiseUseCase.createFranchise(franchiseName))
				.expectError(RuntimeException.class)
				.verify();
	}
}
