package com.nequi.franchise.domain.usecase;

import com.nequi.franchise.domain.api.FranchiseServicePort;
import com.nequi.franchise.domain.enums.TechnicalMessage;
import com.nequi.franchise.domain.exceptions.BusinessException;
import com.nequi.franchise.domain.model.Franchise;
import com.nequi.franchise.domain.model.TopStockProduct;
import com.nequi.franchise.domain.spi.FranchisePersistencePort;
import com.nequi.franchise.domain.spi.ProductPersistencePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
public class FranchiseUseCase implements FranchiseServicePort {

	private final FranchisePersistencePort franchisePersistencePort;
	private final ProductPersistencePort productPersistencePort;

	@Override
	public Mono<Franchise> createFranchise(String name) {
		log.info("Creating franchise with name: {}", name);
		
		return franchisePersistencePort.existsByName(name)
				.filter(exists -> !exists)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.FRANCHISE_ALREADY_EXISTS)))
				.then(Mono.just(Franchise.create(name)))
				.flatMap(franchisePersistencePort::save)
				.doOnSuccess(franchise -> log.info("Franchise created successfully with ID: {}", franchise.id()))
				.doOnError(error -> log.error("Error creating franchise: {}", error.getMessage()));
	}

	@Override
	public Mono<Franchise> updateFranchiseName(String franchiseId, String newName) {
		log.info("Updating franchise name for ID: {} to: {}", franchiseId, newName);
		
		return franchisePersistencePort.findById(franchiseId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.FRANCHISE_NOT_FOUND)))
				.flatMap(franchise -> {
					// Check if name is actually changing
					if (franchise.name().equals(newName.trim())) {
						return Mono.just(franchise);
					}
					
					// Check uniqueness of new name
					return franchisePersistencePort.existsByName(newName.trim())
							.filter(exists -> !exists)
							.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.FRANCHISE_ALREADY_EXISTS)))
							.then(Mono.just(franchise.updateName(newName)))
							.flatMap(franchisePersistencePort::save);
				})
				.doOnSuccess(franchise -> log.info("Franchise name updated successfully for ID: {}", franchiseId))
				.doOnError(error -> log.error("Error updating franchise name: {}", error.getMessage()));
	}

	@Override
	public Mono<Franchise> getFranchiseById(String franchiseId) {
		log.info("Getting franchise by ID: {}", franchiseId);
		
		return franchisePersistencePort.findById(franchiseId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.FRANCHISE_NOT_FOUND)))
				.doOnSuccess(franchise -> log.info("Franchise retrieved successfully: {}", franchise.name()))
				.doOnError(error -> log.error("Error getting franchise: {}", error.getMessage()));
	}

	@Override
	public Mono<Boolean> existsByName(String name) {
		log.debug("Checking if franchise exists by name: {}", name);
		
		return franchisePersistencePort.existsByName(name)
				.doOnNext(exists -> log.debug("Franchise exists by name: {}", exists));
	}

	@Override
	public Flux<TopStockProduct> getTopStockProductsByFranchise(String franchiseId) {
		log.info("Getting top stock products for franchise ID: {}", franchiseId);
		
		return franchisePersistencePort.findById(franchiseId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.FRANCHISE_NOT_FOUND)))
				.thenMany(productPersistencePort.findTopStockProductsByFranchiseId(franchiseId))
				.doOnComplete(() -> log.info("Top stock products retrieved successfully for franchise: {}", franchiseId))
				.doOnError(error -> log.error("Error getting top stock products: {}", error.getMessage()));
	}
}
