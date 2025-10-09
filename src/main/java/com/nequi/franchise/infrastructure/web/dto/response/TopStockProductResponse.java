package com.nequi.franchise.infrastructure.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Top stock product per branch response")
public class TopStockProductResponse {
    
    @Schema(description = "Branch unique identifier", example = "507f1f77bcf86cd799439012")
    private String branchId;
    
    @Schema(description = "Branch name", example = "Downtown Branch")
    private String branchName;
    
    @Schema(description = "Product unique identifier", example = "507f1f77bcf86cd799439013")
    private String productId;
    
    @Schema(description = "Product name", example = "Big Mac")
    private String productName;
    
    @Schema(description = "Stock quantity", example = "150")
    private Integer stock;
}
