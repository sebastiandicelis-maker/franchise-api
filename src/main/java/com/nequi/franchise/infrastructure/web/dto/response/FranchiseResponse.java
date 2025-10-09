package com.nequi.franchise.infrastructure.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Franchise information response")
public class FranchiseResponse {
    
    @Schema(description = "Franchise unique identifier", example = "507f1f77bcf86cd799439011", required = true)
    private String id;
    
    @Schema(description = "Franchise name", example = "McDonald's", required = true)
    private String name;
    
    @Schema(description = "List of branch IDs belonging to this franchise")
    private List<String> branchIds;
    
    @Schema(description = "Creation timestamp", example = "2024-01-01T10:00:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Last update timestamp", example = "2024-01-01T10:00:00")
    private LocalDateTime updatedAt;
}
