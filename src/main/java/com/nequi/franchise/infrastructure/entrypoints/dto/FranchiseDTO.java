package com.nequi.franchise.infrastructure.entrypoints.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FranchiseDTO {
    private String id;
    private String name;
    private List<String> branchIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
