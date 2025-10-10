package com.nequi.franchise.infrastructure.entrypoints.mapper;

import com.nequi.franchise.domain.model.Branch;
import com.nequi.franchise.infrastructure.entrypoints.dto.BranchDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BranchMapper {
    
    BranchDTO branchToDTO(Branch branch);
}
