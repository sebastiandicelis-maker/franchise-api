package com.nequi.franchise.domain.api;

import com.nequi.franchise.domain.model.Product;
import reactor.core.publisher.Mono;

public interface ProductServicePort {
	
	Mono<Product> addProductToBranch(String branchId, String productName, Integer stock);
	
	Mono<Product> removeProductFromBranch(String branchId, String productId);
	
	Mono<Product> updateProductStock(String productId, Integer newStock);
	
	Mono<Product> updateProductName(String productId, String newName);
	
	Mono<Product> getProductById(String productId);
	
	Mono<Boolean> existsById(String productId);
}
