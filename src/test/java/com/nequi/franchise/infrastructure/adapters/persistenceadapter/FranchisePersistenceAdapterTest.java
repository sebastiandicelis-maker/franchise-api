package com.nequi.franchise.infrastructure.adapters.persistenceadapter;

import com.nequi.franchise.domain.model.Franchise;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.FranchiseEntity;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.mapper.FranchiseEntityMapper;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository.FranchiseRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchisePersistenceAdapterTest {

	@Mock
	private FranchiseRepository franchiseRepository;

	@Mock
	private FranchiseEntityMapper franchiseEntityMapper;

	private FranchisePersistenceAdapter franchisePersistenceAdapter;

	@BeforeEach
	void setUp() {
		franchisePersistenceAdapter = new FranchisePersistenceAdapter(franchiseRepository, franchiseEntityMapper);
	}

	@Test
	void shouldSaveFranchiseSuccessfully() {
		// Given
		Franchise franchise = new Franchise("123", "Test Franchise", List.of(), LocalDateTime.now(), LocalDateTime.now());
		FranchiseEntity entity = new FranchiseEntity("123", "Test Franchise", List.of(), LocalDateTime.now(), LocalDateTime.now());

		when(franchiseEntityMapper.toEntity(franchise)).thenReturn(entity);
		when(franchiseRepository.save(entity)).thenReturn(Mono.just(entity));
		when(franchiseEntityMapper.toDomain(entity)).thenReturn(franchise);

		// When & Then
		StepVerifier.create(franchisePersistenceAdapter.save(franchise))
				.expectNext(franchise)
				.verifyComplete();
	}

	@Test
	void shouldFindFranchiseByIdSuccessfully() {
		// Given
		String franchiseId = "123";
		Franchise franchise = new Franchise(franchiseId, "Test Franchise", List.of(), LocalDateTime.now(), LocalDateTime.now());
		FranchiseEntity entity = new FranchiseEntity(franchiseId, "Test Franchise", List.of(), LocalDateTime.now(), LocalDateTime.now());

		when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(entity));
		when(franchiseEntityMapper.toDomain(entity)).thenReturn(franchise);

		// When & Then
		StepVerifier.create(franchisePersistenceAdapter.findById(franchiseId))
				.expectNext(franchise)
				.verifyComplete();
	}

	@Test
	void shouldReturnEmptyWhenFranchiseNotFound() {
		// Given
		String franchiseId = "123";

		when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(franchisePersistenceAdapter.findById(franchiseId))
				.verifyComplete();
	}

	@Test
	void shouldCheckFranchiseExistsByNameSuccessfully() {
		// Given
		String franchiseName = "Test Franchise";

		when(franchiseRepository.existsByName(franchiseName)).thenReturn(Mono.just(true));

		// When & Then
		StepVerifier.create(franchisePersistenceAdapter.existsByName(franchiseName))
				.expectNext(true)
				.verifyComplete();
	}

	@Test
	void shouldDeleteFranchiseByIdSuccessfully() {
		// Given
		String franchiseId = "123";

		when(franchiseRepository.deleteById(franchiseId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(franchisePersistenceAdapter.deleteById(franchiseId))
				.verifyComplete();
	}
}