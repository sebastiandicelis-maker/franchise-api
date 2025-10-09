package com.nequi.franchise.infrastructure.repository.mongodb;

import com.nequi.franchise.domain.model.product.Product;
import com.nequi.franchise.domain.model.product.TopStockProduct;
import com.nequi.franchise.domain.repository.ProductRepository;
import com.nequi.franchise.infrastructure.repository.entity.BranchEntity;
import com.nequi.franchise.infrastructure.repository.entity.ProductEntity;
import com.nequi.franchise.infrastructure.repository.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Repository
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {
    
    private final ReactiveMongoTemplate mongoTemplate;
    private final ProductMapper productMapper;
    
    @Override
    public Mono<Product> save(Product product) {
        log.debug("Saving product: {}", product.getName());
        ProductEntity entity = productMapper.toEntity(product);
        return mongoTemplate.save(entity)
                .map(productMapper::toDomain)
                .doOnSuccess(savedProduct -> log.debug("Product saved successfully with ID: {}", savedProduct.getId()))
                .doOnError(error -> log.error("Error saving product: {}", error.getMessage()));
    }
    
    @Override
    public Mono<Product> findById(String id) {
        log.debug("Finding product by ID: {}", id);
        Query query = new Query(Criteria.where("_id").is(id));
        return mongoTemplate.findOne(query, ProductEntity.class)
                .map(productMapper::toDomain)
                .doOnSuccess(product -> log.debug("Product found with ID {}: {}", id, product != null))
                .doOnError(error -> log.error("Error finding product by ID: {}", error.getMessage()));
    }
    
    @Override
    public Mono<Product> findByNameAndBranchId(String name, String branchId) {
        log.debug("Finding product by name '{}' and branch ID: {}", name, branchId);
        Query query = new Query(Criteria.where("name").is(name).and("branchId").is(branchId));
        return mongoTemplate.findOne(query, ProductEntity.class)
                .map(productMapper::toDomain)
                .doOnSuccess(product -> log.debug("Product found with name '{}' in branch {}: {}", name, branchId, product != null))
                .doOnError(error -> log.error("Error finding product by name and branch: {}", error.getMessage()));
    }
    
    @Override
    public Mono<Void> deleteById(String id) {
        log.debug("Deleting product by ID: {}", id);
        Query query = new Query(Criteria.where("_id").is(id));
        return mongoTemplate.remove(query, ProductEntity.class)
                .then()
                .doOnSuccess(v -> log.debug("Product deleted successfully with ID: {}", id))
                .doOnError(error -> log.error("Error deleting product: {}", error.getMessage()));
    }
    
    @Override
    public Mono<Boolean> existsById(String id) {
        log.debug("Checking if product exists by ID: {}", id);
        Query query = new Query(Criteria.where("_id").is(id));
        return mongoTemplate.exists(query, ProductEntity.class)
                .doOnSuccess(exists -> log.debug("Product exists with ID {}: {}", id, exists))
                .doOnError(error -> log.error("Error checking product existence: {}", error.getMessage()));
    }
    
    @Override
    public Mono<Boolean> existsByNameAndBranchId(String name, String branchId) {
        log.debug("Checking if product exists by name '{}' and branch ID: {}", name, branchId);
        Query query = new Query(Criteria.where("name").is(name).and("branchId").is(branchId));
        return mongoTemplate.exists(query, ProductEntity.class)
                .doOnSuccess(exists -> log.debug("Product exists with name '{}' in branch {}: {}", name, branchId, exists))
                .doOnError(error -> log.error("Error checking product existence: {}", error.getMessage()));
    }
    
    @Override
    public Flux<TopStockProduct> findTopStockProductsByFranchiseId(String franchiseId) {
        log.debug("Finding top stock products by franchise ID: {}", franchiseId);
        
        // First, get all branches for the franchise
        Query branchQuery = new Query(Criteria.where("franchiseId").is(franchiseId));
        
        return mongoTemplate.find(branchQuery, BranchEntity.class)
                .flatMap(branch -> {
                    // For each branch, find the product with highest stock
                    Query productQuery = new Query(Criteria.where("branchId").is(branch.getId()));
                    productQuery.with(Sort.by(Sort.Direction.DESC, "stock"));
                    productQuery.limit(1);
                    
                    return mongoTemplate.findOne(productQuery, ProductEntity.class)
                            .map(product -> TopStockProduct.builder()
                                    .branchId(branch.getId())
                                    .branchName(branch.getName())
                                    .productId(product.getId())
                                    .productName(product.getName())
                                    .stock(product.getStock())
                                    .build());
                })
                .doOnComplete(() -> log.debug("Retrieved top stock products for franchise: {}", franchiseId))
                .doOnError(error -> log.error("Error finding top stock products: {}", error.getMessage()));
    }
}
