package com.nequi.franchise.infrastructure.repository.mapper;

import com.nequi.franchise.domain.model.franchise.Franchise;
import com.nequi.franchise.infrastructure.repository.entity.FranchiseEntity;
import org.springframework.stereotype.Component;

@Component
public class FranchiseMapper {

    public FranchiseEntity toEntity(Franchise domain) {
        if (domain == null) {
            return null;
        }
        
        return FranchiseEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .branchIds(domain.getBranchIds())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
    
    public Franchise toDomain(FranchiseEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Franchise.builder()
                .id(entity.getId())
                .name(entity.getName())
                .branchIds(entity.getBranchIds())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
    
}
