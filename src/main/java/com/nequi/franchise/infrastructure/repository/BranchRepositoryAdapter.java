package com.nequi.franchise.infrastructure.repository;

import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.domain.repository.BranchRepository;
import com.nequi.franchise.infrastructure.repository.entity.BranchEntity;
import com.nequi.franchise.infrastructure.repository.mapper.BranchMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Slf4j
@Repository
@RequiredArgsConstructor
public class BranchRepositoryAdapter implements BranchRepository {
    
    private final ReactiveMongoTemplate mongoTemplate;
    private final BranchMapper branchMapper;
    
    @Override
    public Mono<Branch> save(Branch branch) {
        log.debug("Saving branch: {} for franchise: {}", branch.getName(), branch.getFranchiseId());
        
        BranchEntity entity = branchMapper.toEntity(branch);
        
        return mongoTemplate.save(entity)
                .map(branchMapper::toDomain)
                .doOnSuccess(saved -> log.debug("Branch saved with ID: {}", saved.getId()))
                .doOnError(error -> log.error("Error saving branch: {}", error.getMessage()));
    }
    
    @Override
    public Mono<Branch> findById(String id) {
        log.debug("Finding branch by ID: {}", id);
        
        return mongoTemplate.findById(id, BranchEntity.class)
                .map(branchMapper::toDomain)
                .doOnSuccess(branch -> {
                    if (branch != null) {
                        log.debug("Found branch: {}", branch.getName());
                    } else {
                        log.debug("Branch not found with ID: {}", id);
                    }
                });
    }
    
    @Override
    public Mono<Boolean> existsById(String id) {
        log.debug("Checking if branch exists by ID: {}", id);
        
        Query query = new Query(Criteria.where("_id").is(id));
        
        return mongoTemplate.exists(query, BranchEntity.class)
                .doOnSuccess(exists -> log.debug("Branch exists with ID {}: {}", id, exists));
    }
    
    @Override
    public Mono<Boolean> existsByNameAndFranchiseId(String name, String franchiseId) {
        log.debug("Checking if branch exists by name: {} and franchise ID: {}", name, franchiseId);
        
        Query query = new Query(Criteria.where("name").is(name)
                .and("franchiseId").is(franchiseId));
        
        return mongoTemplate.exists(query, BranchEntity.class)
                .doOnSuccess(exists -> log.debug("Branch exists with name {} in franchise {}: {}", name, franchiseId, exists));
    }
    
    @Override
    public Mono<Void> deleteById(String id) {
        log.debug("Deleting branch by ID: {}", id);
        
        Query query = new Query(Criteria.where("_id").is(id));
        
        return mongoTemplate.remove(query, BranchEntity.class)
                .then()
                .doOnSuccess(unused -> log.debug("Branch deleted with ID: {}", id))
                .doOnError(error -> log.error("Error deleting branch: {}", error.getMessage()));
    }
}
