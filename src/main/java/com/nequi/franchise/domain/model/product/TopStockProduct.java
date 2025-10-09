package com.nequi.franchise.domain.model.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopStockProduct {
    
    private String branchId;
    private String branchName;
    private String productId;
    private String productName;
    private Integer stock;
    
    public static TopStockProduct of(String branchId, String branchName, Product product) {
        return TopStockProduct.builder()
                .branchId(branchId)
                .branchName(branchName)
                .productId(product.getId())
                .productName(product.getName())
                .stock(product.getStock())
                .build();
    }
}
