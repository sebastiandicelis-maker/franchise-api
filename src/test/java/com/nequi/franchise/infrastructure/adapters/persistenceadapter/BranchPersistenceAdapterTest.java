package com.nequi.franchise.infrastructure.adapters.persistenceadapter;

import com.nequi.franchise.domain.model.Branch;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.BranchEntity;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.mapper.BranchEntityMapper;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository.BranchRepository;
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
class BranchPersistenceAdapterTest {

	@Mock
	private BranchRepository branchRepository;

	@Mock
	private BranchEntityMapper branchEntityMapper;

	private BranchPersistenceAdapter branchPersistenceAdapter;

	@BeforeEach
	void setUp() {
		branchPersistenceAdapter = new BranchPersistenceAdapter(branchRepository, branchEntityMapper);
	}

	@Test
	void shouldSaveBranchSuccessfully() {
		// Given
		Branch branch = new Branch("123", "Test Branch", "franchise123", List.of(), LocalDateTime.now(), LocalDateTime.now());
		BranchEntity entity = new BranchEntity("123", "Test Branch", "franchise123", List.of(), LocalDateTime.now(), LocalDateTime.now());

		when(branchEntityMapper.toEntity(branch)).thenReturn(entity);
		when(branchRepository.save(entity)).thenReturn(Mono.just(entity));
		when(branchEntityMapper.toDomain(entity)).thenReturn(branch);

		// When & Then
		StepVerifier.create(branchPersistenceAdapter.save(branch))
				.expectNext(branch)
				.verifyComplete();
	}

	@Test
	void shouldFindBranchByIdSuccessfully() {
		// Given
		String branchId = "123";
		Branch branch = new Branch(branchId, "Test Branch", "franchise123", List.of(), LocalDateTime.now(), LocalDateTime.now());
		BranchEntity entity = new BranchEntity(branchId, "Test Branch", "franchise123", List.of(), LocalDateTime.now(), LocalDateTime.now());

		when(branchRepository.findById(branchId)).thenReturn(Mono.just(entity));
		when(branchEntityMapper.toDomain(entity)).thenReturn(branch);

		// When & Then
		StepVerifier.create(branchPersistenceAdapter.findById(branchId))
				.expectNext(branch)
				.verifyComplete();
	}

	@Test
	void shouldReturnEmptyWhenBranchNotFound() {
		// Given
		String branchId = "123";

		when(branchRepository.findById(branchId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(branchPersistenceAdapter.findById(branchId))
				.verifyComplete();
	}

	@Test
	void shouldDeleteBranchByIdSuccessfully() {
		// Given
		String branchId = "123";

		when(branchRepository.deleteById(branchId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(branchPersistenceAdapter.deleteById(branchId))
				.verifyComplete();
	}
}