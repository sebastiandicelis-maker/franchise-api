package com.nequi.franchise.infrastructure.web.mapper;

import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.infrastructure.web.dto.response.BranchResponse;
import org.springframework.stereotype.Component;

@Component
public class BranchWebMapper {
    
    /**
     * Maps a Branch domain object to a BranchResponse
     * 
     * @param branch the domain branch
     * @return BranchResponse the response DTO
     */
    public BranchResponse toResponse(Branch branch) {
        if (branch == null) {
            return null;
        }
        
        return BranchResponse.builder()
                .id(branch.getId())
                .name(branch.getName())
                .franchiseId(branch.getFranchiseId())
                .productIds(branch.getProductIds())
                .createdAt(branch.getCreatedAt())
                .updatedAt(branch.getUpdatedAt())
                .build();
    }
}
