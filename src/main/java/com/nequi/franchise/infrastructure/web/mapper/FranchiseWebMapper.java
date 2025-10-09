package com.nequi.franchise.infrastructure.web.mapper;

import com.nequi.franchise.domain.model.franchise.Franchise;
import com.nequi.franchise.infrastructure.web.dto.response.FranchiseResponse;
import org.springframework.stereotype.Component;

@Component
public class FranchiseWebMapper {
    
    public FranchiseResponse toResponse(Franchise franchise) {
        if (franchise == null) {
            return null;
        }
        
        return FranchiseResponse.builder()
                .id(franchise.getId())
                .name(franchise.getName())
                .branchIds(franchise.getBranchIds())
                .createdAt(franchise.getCreatedAt())
                .updatedAt(franchise.getUpdatedAt())
                .build();
    }

}
