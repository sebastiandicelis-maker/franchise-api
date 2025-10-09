package com.nequi.franchise.infrastructure.web.mapper;

import com.nequi.franchise.domain.model.product.Product;
import com.nequi.franchise.infrastructure.web.dto.response.ProductResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductWebMapper {
    
    public ProductResponse toResponse(Product product) {
        if (product == null) {
            return null;
        }
        
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .stock(product.getStock())
                .branchId(product.getBranchId())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
