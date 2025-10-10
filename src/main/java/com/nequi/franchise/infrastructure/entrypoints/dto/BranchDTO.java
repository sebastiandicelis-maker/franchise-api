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
public class BranchDTO {
    private String id;
    private String name;
    private String franchiseId;
    private List<String> productIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
