package com.nequi.franchise.domain.spi;

import com.nequi.franchise.domain.model.Branch;
import reactor.core.publisher.Mono;

public interface BranchPersistencePort {
	
	Mono<Branch> save(Branch branch);
	
	Mono<Branch> findById(String id);
	
	Mono<Boolean> existsById(String id);
	
	Mono<Void> deleteById(String id);
}
