package com.nequi.franchise.infrastructure.adapters.persistenceadapter;

import com.nequi.franchise.domain.model.Franchise;
import com.nequi.franchise.domain.spi.FranchisePersistencePort;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.FranchiseEntity;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.mapper.FranchiseEntityMapper;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class FranchisePersistenceAdapter implements FranchisePersistencePort {

	private final FranchiseRepository franchiseRepository;
	private final FranchiseEntityMapper franchiseEntityMapper;

	@Override
	public Mono<Franchise> save(Franchise franchise) {
		log.debug("Saving franchise: {}", franchise.name());
		FranchiseEntity entity = franchiseEntityMapper.toEntity(franchise);
		return franchiseRepository.save(entity)
				.map(franchiseEntityMapper::toDomain);
	}

	@Override
	public Mono<Franchise> findById(String id) {
		log.debug("Finding franchise by ID: {}", id);
		return franchiseRepository.findById(id)
				.map(franchiseEntityMapper::toDomain);
	}

	@Override
	public Mono<Boolean> existsByName(String name) {
		log.debug("Checking if franchise exists by name: {}", name);
		return franchiseRepository.existsByName(name);
	}

	@Override
	public Mono<Void> deleteById(String id) {
		log.debug("Deleting franchise by ID: {}", id);
		return franchiseRepository.deleteById(id).then();
	}
}