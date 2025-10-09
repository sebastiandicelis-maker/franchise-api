package com.nequi.franchise.domain.repository;

import com.nequi.franchise.domain.model.product.Product;
import com.nequi.franchise.domain.model.product.TopStockProduct;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository {
    
    /**
     * Save a product entity
     * @param product the product to save
     * @return Mono of the saved product
     */
    Mono<Product> save(Product product);
    
    /**
     * Find a product by its ID
     * @param id the product ID
     * @return Mono of the product if found, empty otherwise
     */
    Mono<Product> findById(String id);
    
    /**
     * Find a product by name within a specific branch
     * @param name the product name
     * @param branchId the branch ID
     * @return Mono of the product if found, empty otherwise
     */
    Mono<Product> findByNameAndBranchId(String name, String branchId);
    
    /**
     * Delete a product by its ID
     * @param id the product ID
     * @return Mono<Void> indicating completion
     */
    Mono<Void> deleteById(String id);
    
    /**
     * Check if a product exists by ID
     * @param id the product ID
     * @return Mono<Boolean> true if exists, false otherwise
     */
    Mono<Boolean> existsById(String id);
    
    /**
     * Check if a product exists by name within a branch
     * @param name the product name
     * @param branchId the branch ID
     * @return Mono<Boolean> true if exists, false otherwise
     */
    Mono<Boolean> existsByNameAndBranchId(String name, String branchId);
    
    /**
     * Find the product with the highest stock for each branch in a franchise
     * This method performs aggregation to get the top stock product per branch
     * @param franchiseId the franchise ID
     * @return Flux of TopStockProduct containing branch and product information
     */
    Flux<TopStockProduct> findTopStockProductsByFranchiseId(String franchiseId);
}
