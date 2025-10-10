package com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository;

import com.nequi.franchise.domain.model.TopStockProduct;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.BranchEntity;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.ProductEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ProductRepository extends ReactiveMongoRepository<ProductEntity, String> {
    
    Mono<Boolean> existsByNameAndBranchId(String name, String branchId);
    
    @Query("{ 'branchId': { $in: ?0 } }")
    Flux<ProductEntity> findByBranchIdIn(java.util.List<String> branchIds);
    
    default Flux<TopStockProduct> findTopStockProductsByFranchiseId(String franchiseId) {
        // This will be implemented in the adapter with custom logic
        return Flux.empty();
    }
}
