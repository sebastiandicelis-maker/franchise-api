package com.nequi.franchise.domain.spi;

import com.nequi.franchise.domain.model.Product;
import com.nequi.franchise.domain.model.TopStockProduct;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductPersistencePort {
	
	Mono<Product> save(Product product);
	
	Mono<Product> findById(String id);
	
	Mono<Boolean> existsById(String id);
	
	Mono<Void> deleteById(String id);
	
	Flux<TopStockProduct> findTopStockProductsByFranchiseId(String franchiseId);
}
