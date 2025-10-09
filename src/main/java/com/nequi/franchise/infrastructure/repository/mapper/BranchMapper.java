package com.nequi.franchise.infrastructure.repository.mapper;

import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.infrastructure.repository.entity.BranchEntity;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {
    
    /**
     * Maps a domain Branch to a BranchEntity
     * 
     * @param branch the domain branch
     * @return BranchEntity the entity representation
     */
    public BranchEntity toEntity(Branch branch) {
        if (branch == null) {
            return null;
        }
        
        return BranchEntity.builder()
                .id(branch.getId())
                .name(branch.getName())
                .franchiseId(branch.getFranchiseId())
                .productIds(branch.getProductIds())
                .createdAt(branch.getCreatedAt())
                .updatedAt(branch.getUpdatedAt())
                .build();
    }
    
    /**
     * Maps a BranchEntity to a domain Branch
     * 
     * @param entity the entity representation
     * @return Branch the domain branch
     */
    public Branch toDomain(BranchEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Branch.builder()
                .id(entity.getId())
                .name(entity.getName())
                .franchiseId(entity.getFranchiseId())
                .productIds(entity.getProductIds())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
