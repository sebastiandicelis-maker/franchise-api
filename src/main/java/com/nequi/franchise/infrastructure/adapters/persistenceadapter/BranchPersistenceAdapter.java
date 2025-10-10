package com.nequi.franchise.infrastructure.adapters.persistenceadapter;

import com.nequi.franchise.domain.model.Branch;
import com.nequi.franchise.domain.spi.BranchPersistencePort;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.BranchEntity;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.mapper.BranchEntityMapper;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class BranchPersistenceAdapter implements BranchPersistencePort {

	private final BranchRepository branchRepository;
	private final BranchEntityMapper branchEntityMapper;

	@Override
	public Mono<Branch> save(Branch branch) {
		log.debug("Saving branch: {}", branch.name());
		BranchEntity entity = branchEntityMapper.toEntity(branch);
		return branchRepository.save(entity)
				.map(branchEntityMapper::toDomain);
	}

	@Override
	public Mono<Branch> findById(String id) {
		log.debug("Finding branch by ID: {}", id);
		return branchRepository.findById(id)
				.map(branchEntityMapper::toDomain);
	}

	@Override
	public Mono<Boolean> existsById(String id) {
		log.debug("Checking if branch exists by ID: {}", id);
		return branchRepository.existsById(id);
	}

	@Override
	public Mono<Void> deleteById(String id) {
		log.debug("Deleting branch by ID: {}", id);
		return branchRepository.deleteById(id).then();
	}
}