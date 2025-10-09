package com.nequi.franchise.infrastructure.web.dto.request;

import com.nequi.franchise.infrastructure.web.validation.ValidName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a new branch")
public class CreateBranchRequest {
    
    @NotBlank(message = "Branch name is required")
    @Size(min = 1, max = 100, message = "Branch name must be between 1 and 100 characters")
    @ValidName(message = "Branch name contains invalid characters")
    @Schema(description = "Name of the branch", example = "Downtown Branch", required = true)
    private String name;
}
