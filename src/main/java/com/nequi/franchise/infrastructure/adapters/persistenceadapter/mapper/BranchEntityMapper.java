package com.nequi.franchise.infrastructure.adapters.persistenceadapter.mapper;

import com.nequi.franchise.domain.model.Branch;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.BranchEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BranchEntityMapper {
    
    BranchEntity toEntity(Branch branch);
    
    Branch toDomain(BranchEntity entity);
}
