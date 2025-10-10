package com.nequi.franchise.infrastructure.entrypoints.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class UpdateFranchiseNameRequest {
    
    @NotBlank(message = "Franchise name cannot be empty")
    @Size(min = 1, max = 100, message = "Franchise name must be between 1 and 100 characters")
    private String name;
}
