package com.nequi.franchise.infrastructure.repository.mongodb;

import com.nequi.franchise.domain.model.franchise.Franchise;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import com.nequi.franchise.infrastructure.repository.entity.FranchiseEntity;
import com.nequi.franchise.infrastructure.repository.mapper.FranchiseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Repository
@RequiredArgsConstructor
public class FranchiseRepositoryAdapter implements FranchiseRepository {
    
    private final ReactiveMongoTemplate mongoTemplate;
    private final FranchiseMapper franchiseMapper;
    
    @Override
    public Mono<Franchise> save(Franchise franchise) {
        log.debug("Saving franchise: {}", franchise.getName());
        
        FranchiseEntity entity = franchiseMapper.toEntity(franchise);
        
        return mongoTemplate.save(entity)
                .map(franchiseMapper::toDomain)
                .doOnSuccess(saved -> log.debug("Franchise saved with ID: {}", saved.getId()))
                .doOnError(error -> log.error("Error saving franchise: {}", error.getMessage()));
    }
    
    @Override
    public Mono<Franchise> findById(String id) {
        log.debug("Finding franchise by ID: {}", id);
        
        return mongoTemplate.findById(id, FranchiseEntity.class)
                .map(franchiseMapper::toDomain)
                .doOnSuccess(franchise -> {
                    if (franchise != null) {
                        log.debug("Found franchise: {}", franchise.getName());
                    } else {
                        log.debug("Franchise not found with ID: {}", id);
                    }
                });
    }
    
    @Override
    public Mono<Franchise> findByName(String name) {
        log.debug("Finding franchise by name: {}", name);
        
        Query query = new Query(Criteria.where("name").is(name));
        
        return mongoTemplate.findOne(query, FranchiseEntity.class)
                .map(franchiseMapper::toDomain)
                .doOnSuccess(franchise -> {
                    if (franchise != null) {
                        log.debug("Found franchise with name: {}", name);
                    } else {
                        log.debug("Franchise not found with name: {}", name);
                    }
                });
    }
    
    @Override
    public Flux<Franchise> findAll() {
        log.debug("Finding all franchises");
        
        return mongoTemplate.findAll(FranchiseEntity.class)
                .map(franchiseMapper::toDomain)
                .doOnComplete(() -> log.debug("Retrieved all franchises"));
    }
    
    @Override
    public Mono<Void> deleteById(String id) {
        log.debug("Deleting franchise by ID: {}", id);
        
        Query query = new Query(Criteria.where("id").is(id));
        
        return mongoTemplate.remove(query, FranchiseEntity.class)
                .then()
                .doOnSuccess(unused -> log.debug("Franchise deleted with ID: {}", id))
                .doOnError(error -> log.error("Error deleting franchise: {}", error.getMessage()));
    }
    
    @Override
    public Mono<Boolean> existsByName(String name) {
        log.debug("Checking if franchise exists by name: {}", name);
        
        Query query = new Query(Criteria.where("name").is(name));
        
        return mongoTemplate.exists(query, FranchiseEntity.class)
                .doOnSuccess(exists -> log.debug("Franchise exists with name {}: {}", name, exists));
    }
    
    @Override
    public Mono<Boolean> existsById(String id) {
        log.debug("Checking if franchise exists by ID: {}", id);
        
        Query query = new Query(Criteria.where("_id").is(id));
        
        return mongoTemplate.exists(query, FranchiseEntity.class)
                .doOnSuccess(exists -> log.debug("Franchise exists with ID {}: {}", id, exists));
    }
}
