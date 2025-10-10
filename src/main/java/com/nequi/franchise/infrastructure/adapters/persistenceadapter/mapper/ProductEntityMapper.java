package com.nequi.franchise.infrastructure.adapters.persistenceadapter.mapper;

import com.nequi.franchise.domain.model.Product;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.ProductEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductEntityMapper {
    
    ProductEntity toEntity(Product product);
    
    Product toDomain(ProductEntity entity);
}
