package com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository;

import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.FranchiseEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface FranchiseRepository extends ReactiveMongoRepository<FranchiseEntity, String> {
    
    Mono<Boolean> existsByName(String name);
}
