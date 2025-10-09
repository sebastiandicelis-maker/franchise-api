package com.nequi.franchise.domain.repository;

import com.nequi.franchise.domain.model.franchise.Franchise;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FranchiseRepository {
    
    Mono<Franchise> save(Franchise franchise);
    
    Mono<Franchise> findById(String id);
    
    Mono<Franchise> findByName(String name);
    
    Flux<Franchise> findAll();
    
    Mono<Void> deleteById(String id);
    
    Mono<Boolean> existsByName(String name);
    
    Mono<Boolean> existsById(String id);
}
