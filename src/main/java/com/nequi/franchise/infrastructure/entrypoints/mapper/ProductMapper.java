package com.nequi.franchise.infrastructure.entrypoints.mapper;

import com.nequi.franchise.domain.model.Product;
import com.nequi.franchise.domain.model.TopStockProduct;
import com.nequi.franchise.infrastructure.entrypoints.dto.ProductDTO;
import com.nequi.franchise.infrastructure.entrypoints.dto.TopStockProductDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    
    ProductDTO productToDTO(Product product);
    
    TopStockProductDTO topStockProductToDTO(TopStockProduct topStockProduct);
}
