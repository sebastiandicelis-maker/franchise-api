package com.nequi.franchise.domain.usecase;

import com.nequi.franchise.domain.api.BranchServicePort;
import com.nequi.franchise.domain.enums.TechnicalMessage;
import com.nequi.franchise.domain.exceptions.BusinessException;
import com.nequi.franchise.domain.model.Branch;
import com.nequi.franchise.domain.spi.BranchPersistencePort;
import com.nequi.franchise.domain.spi.FranchisePersistencePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
public class BranchUseCase implements BranchServicePort {

	private final BranchPersistencePort branchPersistencePort;
	private final FranchisePersistencePort franchisePersistencePort;

	@Override
	public Mono<Branch> addBranchToFranchise(String franchiseId, String branchName) {
		log.info("Adding branch '{}' to franchise ID: {}", branchName, franchiseId);
		
		return franchisePersistencePort.findById(franchiseId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.FRANCHISE_NOT_FOUND)))
				.then(Mono.just(Branch.create(branchName, franchiseId)))
				.flatMap(branchPersistencePort::save)
				.doOnSuccess(branch -> log.info("Branch created successfully with ID: {} for franchise: {}", 
					branch.id(), franchiseId))
				.doOnError(error -> log.error("Error adding branch to franchise: {}", error.getMessage()));
	}

	@Override
	public Mono<Branch> updateBranchName(String branchId, String newName) {
		log.info("Updating branch name for ID: {} to: {}", branchId, newName);
		
		return branchPersistencePort.findById(branchId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.BRANCH_NOT_FOUND)))
				.map(branch -> branch.updateName(newName))
				.flatMap(branchPersistencePort::save)
				.doOnSuccess(branch -> log.info("Branch name updated successfully for ID: {}", branchId))
				.doOnError(error -> log.error("Error updating branch name: {}", error.getMessage()));
	}

	@Override
	public Mono<Branch> getBranchById(String branchId) {
		log.info("Getting branch by ID: {}", branchId);
		
		return branchPersistencePort.findById(branchId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.BRANCH_NOT_FOUND)))
				.doOnSuccess(branch -> log.info("Branch retrieved successfully: {}", branch.name()))
				.doOnError(error -> log.error("Error getting branch: {}", error.getMessage()));
	}

	@Override
	public Mono<Boolean> existsById(String branchId) {
		log.debug("Checking if branch exists by ID: {}", branchId);
		
		return branchPersistencePort.existsById(branchId)
				.doOnNext(exists -> log.debug("Branch exists by ID: {}", exists));
	}
}
