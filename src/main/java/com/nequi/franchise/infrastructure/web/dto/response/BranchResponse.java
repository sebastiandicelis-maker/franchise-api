package com.nequi.franchise.infrastructure.web.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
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
@Schema(description = "Branch information response")
public class BranchResponse {
    
    @Schema(description = "Unique identifier of the branch", example = "507f1f77bcf86cd799439011")
    private String id;
    
    @Schema(description = "Name of the branch", example = "Downtown Branch")
    private String name;
    
    @Schema(description = "ID of the franchise this branch belongs to", example = "507f1f77bcf86cd799439012")
    private String franchiseId;
    
    @Schema(description = "List of product IDs in this branch", example = "[\"507f1f77bcf86cd799439013\", \"507f1f77bcf86cd799439014\"]")
    private List<String> productIds;
    
    @Schema(description = "Date and time when the branch was created", example = "2024-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
    
    @Schema(description = "Date and time when the branch was last updated", example = "2024-01-15T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}
