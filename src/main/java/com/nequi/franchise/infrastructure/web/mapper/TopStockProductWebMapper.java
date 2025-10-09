package com.nequi.franchise.infrastructure.web.mapper;

import com.nequi.franchise.domain.model.product.TopStockProduct;
import com.nequi.franchise.infrastructure.web.dto.response.TopStockProductResponse;
import org.springframework.stereotype.Component;

@Component
public class TopStockProductWebMapper {
    
    public TopStockProductResponse toResponse(TopStockProduct topStockProduct) {
        if (topStockProduct == null) {
            return null;
        }
        
        return TopStockProductResponse.builder()
                .branchId(topStockProduct.getBranchId())
                .branchName(topStockProduct.getBranchName())
                .productId(topStockProduct.getProductId())
                .productName(topStockProduct.getProductName())
                .stock(topStockProduct.getStock())
                .build();
    }
}
