package com.nequi.franchise.infrastructure.repository.mapper;

import com.nequi.franchise.domain.model.product.Product;
import com.nequi.franchise.infrastructure.repository.entity.ProductEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    
    public Product toDomain(ProductEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return Product.builder()
                .id(entity.getId())
                .name(entity.getName())
                .stock(entity.getStock())
                .branchId(entity.getBranchId())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
    
    public ProductEntity toEntity(Product domain) {
        if (domain == null) {
            return null;
        }
        
        return ProductEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .stock(domain.getStock())
                .branchId(domain.getBranchId())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
