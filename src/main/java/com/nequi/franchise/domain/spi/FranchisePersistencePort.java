package com.nequi.franchise.domain.spi;

import com.nequi.franchise.domain.model.Franchise;
import reactor.core.publisher.Mono;

public interface FranchisePersistencePort {
	
	Mono<Franchise> save(Franchise franchise);
	
	Mono<Franchise> findById(String id);
	
	Mono<Boolean> existsByName(String name);
	
	Mono<Void> deleteById(String id);
}
