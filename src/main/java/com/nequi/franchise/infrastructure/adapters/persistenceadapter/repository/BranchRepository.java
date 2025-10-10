package com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository;

import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.BranchEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface BranchRepository extends ReactiveMongoRepository<BranchEntity, String> {
    
    Mono<Boolean> existsByNameAndFranchiseId(String name, String franchiseId);
}
