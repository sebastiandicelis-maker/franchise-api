package com.nequi.franchise.infrastructure.web.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    
    private String id;
    private String name;
    private Integer stock;
    private String branchId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
