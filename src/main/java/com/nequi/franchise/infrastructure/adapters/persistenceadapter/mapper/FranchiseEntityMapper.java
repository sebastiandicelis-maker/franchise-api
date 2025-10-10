package com.nequi.franchise.infrastructure.adapters.persistenceadapter.mapper;

import com.nequi.franchise.domain.model.Franchise;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.FranchiseEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FranchiseEntityMapper {
    
    FranchiseEntity toEntity(Franchise franchise);
    
    Franchise toDomain(FranchiseEntity entity);
}
