package com.nequi.franchise.domain.api;

import com.nequi.franchise.domain.model.Franchise;
import com.nequi.franchise.domain.model.TopStockProduct;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FranchiseServicePort {
	
	Mono<Franchise> createFranchise(String name);
	
	Mono<Franchise> updateFranchiseName(String franchiseId, String newName);
	
	Mono<Franchise> getFranchiseById(String franchiseId);
	
	Mono<Boolean> existsByName(String name);
	
	Flux<TopStockProduct> getTopStockProductsByFranchise(String franchiseId);
}
